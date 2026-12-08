package io.github.phs314.quicktts.bot.guild.application.support;

import io.github.phs314.quicktts.bot.guild.application.port.out.BotOwnerPort;
import io.github.phs314.quicktts.bot.guild.domain.NotBotOwnerException;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 허용 목록 유스케이스들이 함께 쓰는 인가 단계 (ADR 0081). 봇 주인인지는 도메인({@code BotOwner})이 정하고,
 * 여기서는 봇 주인을 알아 오고 거절을 감사 기록으로 남긴다.
 * 유스케이스가 아니므로 입력 포트를 구현하지 않고, 트랜잭션은 부르는 서비스가 정한다. 같은 컨텍스트의 서비스만 쓴다.
 */
@Component
@RequiredArgsConstructor
public class BotOwnerAuthorizer {

    private final BotOwnerPort botOwnerPort;
    private final AuditPort auditPort;

    /**
     * @param operation 감사 기록에 남길 하려던 일 (add, remove, list)
     * @throws NotBotOwnerException 봇 주인이 아닐 때
     */
    public void authorize(DiscordUserId requester, String operation) {
        try {
            botOwnerPort.owner().authorize(requester);
        } catch (NotBotOwnerException e) {
            auditPort.record(AuditEvent.denied("allowlist.denied").by(requester).with("operation", operation));
            throw e;
        }
    }
}
