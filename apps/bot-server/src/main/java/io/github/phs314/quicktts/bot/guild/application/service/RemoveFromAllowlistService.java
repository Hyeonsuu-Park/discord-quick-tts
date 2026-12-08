package io.github.phs314.quicktts.bot.guild.application.service;

import io.github.phs314.quicktts.bot.guild.application.exception.NotBotOwnerException;
import io.github.phs314.quicktts.bot.guild.application.port.in.RemoveFromAllowlistUseCase;
import io.github.phs314.quicktts.bot.guild.application.port.in.command.RemoveFromAllowlistCommand;
import io.github.phs314.quicktts.bot.guild.application.port.out.AllowedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.BotOwnerPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.GuildAllowlistEventPort;
import io.github.phs314.quicktts.bot.guild.domain.event.GuildRemovedFromAllowlist;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RemoveFromAllowlistService implements RemoveFromAllowlistUseCase {

    private final BotOwnerPort botOwnerPort;
    private final AllowedGuildPort allowedGuildPort;
    private final GuildAllowlistEventPort guildAllowlistEventPort;
    private final AuditPort auditPort;

    /** 목록에서 빼기만 하고, 봇이 그 서버에서 나가는 일은 커밋 뒤에 이벤트를 받는 쪽이 한다 (ADR 0033). */
    @Override
    @Transactional
    public boolean remove(RemoveFromAllowlistCommand command) {
        requireOwner(command.requester());
        boolean removed = allowedGuildPort.delete(command.guildId());
        if (removed) {
            guildAllowlistEventPort.publish(new GuildRemovedFromAllowlist(command.guildId()));
        }
        auditPort.record(AuditEvent.success("allowlist.removed").by(command.requester())
                .with("guild", command.guildId().value())
                .with("changed", removed));
        return removed;
    }

    private void requireOwner(DiscordUserId requester) {
        if (!botOwnerPort.owner().equals(requester)) {
            auditPort.record(AuditEvent.denied("allowlist.denied").by(requester).with("operation", "remove"));
            throw new NotBotOwnerException(requester);
        }
    }
}
