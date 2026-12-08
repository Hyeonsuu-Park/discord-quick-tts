package io.github.phs314.quicktts.bot.shared.adapter.out.audit;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.github.phs314.quicktts.bot.shared.adapter.MdcKeys;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class AuditLogAdapterTest {

    private static final DiscordUserId USER = new DiscordUserId(42L);

    private final AuditLogAdapter adapter = new AuditLogAdapter();
    private final Logger logger = (Logger) LoggerFactory.getLogger(AuditLogAdapter.LOGGER);
    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();

    @BeforeEach
    void setUp() {
        appender.start();
        logger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
        MDC.clear();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void 사건_결과_행위자_세부를_한_줄로_남기고_키_값으로도_붙인다() {
        adapter.record(AuditEvent.success("device.registered").by(USER).with("device-name", "현수 PC"));

        ILoggingEvent event = appender.list.getFirst();
        assertThat(event.getFormattedMessage())
                .isEqualTo("audit event=device.registered outcome=success actor=42 device-name=\"현수 PC\"");
        assertThat(event.getKeyValuePairs()).extracting(pair -> pair.key + "=" + pair.value)
                .containsExactly("event=device.registered", "outcome=success", "actor=42", "device-name=현수 PC");
    }

    @Test
    void 행위자를_정하지_않으면_성공은_봇_서버_실패는_모르는_사람이다() {
        adapter.record(AuditEvent.success("guild.left"));
        adapter.record(AuditEvent.failure("device-token.rejected"));

        assertThat(appender.list).extracting(ILoggingEvent::getFormattedMessage).containsExactly(
                "audit event=guild.left outcome=success actor=system",
                "audit event=device-token.rejected outcome=failure actor=anonymous");
    }

    @Test
    void 웹_요청이면_MDC_의_보낸_곳_IP_를_붙인다() {
        MDC.put(MdcKeys.CLIENT_IP, "203.0.113.7");

        adapter.record(AuditEvent.failure("device.registration-rejected").with("reason", "invalid-pairing-code"));

        assertThat(appender.list.getFirst().getFormattedMessage()).isEqualTo(
                "audit event=device.registration-rejected outcome=failure actor=anonymous reason=invalid-pairing-code ip=203.0.113.7");
    }

    @Test
    void 트랜잭션_안의_성공은_커밋된_뒤에_남는다() {
        TransactionSynchronizationManager.initSynchronization();
        MDC.put(MdcKeys.CLIENT_IP, "203.0.113.7");

        adapter.record(AuditEvent.success("allowlist.added").by(USER));
        MDC.clear();
        assertThat(appender.list).isEmpty();

        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        // 기록을 부탁한 때의 IP 를 붙인다.
        assertThat(appender.list).extracting(ILoggingEvent::getFormattedMessage)
                .containsExactly("audit event=allowlist.added outcome=success actor=42 ip=203.0.113.7");
    }

    @Test
    void 트랜잭션이_롤백되면_성공은_남지_않는다() {
        TransactionSynchronizationManager.initSynchronization();

        adapter.record(AuditEvent.success("allowlist.added").by(USER));
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));

        assertThat(appender.list).isEmpty();
    }

    @Test
    void 트랜잭션_안이라도_거절은_롤백과_상관없이_바로_남는다() {
        TransactionSynchronizationManager.initSynchronization();

        adapter.record(AuditEvent.denied("allowlist.denied").by(USER).with("operation", "add"));

        assertThat(appender.list).extracting(ILoggingEvent::getFormattedMessage)
                .containsExactly("audit event=allowlist.denied outcome=denied actor=42 operation=add");
    }
}
