package io.github.phs314.quicktts.bot.guild.application.support;

import io.github.phs314.quicktts.bot.guild.application.port.out.BotOwnerPort;
import io.github.phs314.quicktts.bot.guild.domain.NotBotOwnerException;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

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
