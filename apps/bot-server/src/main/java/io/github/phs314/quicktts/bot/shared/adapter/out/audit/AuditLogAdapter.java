package io.github.phs314.quicktts.bot.shared.adapter.out.audit;

import io.github.phs314.quicktts.bot.shared.adapter.MdcKeys;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.spi.LoggingEventBuilder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 감사 기록을 로거 {@value #LOGGER} 에 한 줄로 남긴다 (ADR 0075, ADR 0080).
 * 한 줄은 {@code audit event=<사건> outcome=<결과> actor=<행위자> <키>=<값> ... ip=<IP>} 모양이라
 * {@code grep "audit event="} 로 모아 본다. 같은 키와 값을 SLF4J 키-값으로도 붙여서, JSON 로그로 바꾸면 그대로 필드가 된다.
 * <p>
 * 보낸 곳 IP 는 웹 요청을 받은 필터가 MDC 에 실어 둔 것을 붙인다. 성공한 일은 트랜잭션 안이면 커밋된 뒤에 남겨서,
 * 롤백된 일이 감사 로그에 성공으로 남지 않게 한다.
 */
@Component
public class AuditLogAdapter implements AuditPort {

    public static final String LOGGER = "quicktts.audit";

    private static final Logger log = LoggerFactory.getLogger(LOGGER);

    @Override
    public void record(AuditEvent event) {
        // 커밋 뒤에는 MDC 가 바뀌었을 수 있어서 지금 값을 잡아 둔다.
        String clientIp = MDC.get(MdcKeys.CLIENT_IP);
        if (event.outcome() == AuditEvent.Outcome.SUCCESS && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    write(event, clientIp);
                }
            });
            return;
        }
        write(event, clientIp);
    }

    private static void write(AuditEvent event, String clientIp) {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("event", event.event());
        fields.put("outcome", event.outcome().name().toLowerCase(Locale.ROOT));
        fields.put("actor", event.actor());
        fields.putAll(event.details());
        if (clientIp != null) {
            fields.put("ip", clientIp);
        }

        LoggingEventBuilder builder = log.atInfo();
        StringBuilder line = new StringBuilder("audit");
        for (Map.Entry<String, String> field : fields.entrySet()) {
            builder = builder.addKeyValue(field.getKey(), field.getValue());
            line.append(' ').append(field.getKey()).append('=').append(quoted(field.getValue()));
        }
        builder.log(line.toString());
    }

    private static String quoted(String value) {
        return value.isEmpty() || value.chars().anyMatch(Character::isWhitespace)
                ? '"' + value.replace("\"", "'") + '"'
                : value;
    }
}
