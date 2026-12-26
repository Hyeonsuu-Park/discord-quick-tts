package io.github.phs314.quicktts.bot.guild.application.service;

import io.github.phs314.quicktts.bot.guild.application.port.in.AddToAllowlistUseCase;
import io.github.phs314.quicktts.bot.guild.application.port.in.command.AddToAllowlistCommand;
import io.github.phs314.quicktts.bot.guild.application.port.out.AllowedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.AllowlistSeedPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.GuildAllowlistConfigPort;
import io.github.phs314.quicktts.bot.guild.application.support.BotOwnerAuthorizer;
import io.github.phs314.quicktts.bot.guild.domain.AllowedGuild;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import java.time.Clock;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AddToAllowlistService implements AddToAllowlistUseCase {

    private final BotOwnerAuthorizer botOwnerAuthorizer;
    private final AllowedGuildPort allowedGuildPort;
    private final AllowlistSeedPort allowlistSeedPort;
    private final GuildAllowlistConfigPort guildAllowlistConfigPort;
    private final Clock clock;
    private final AuditPort auditPort;

    @Override
    @Transactional
    public boolean add(AddToAllowlistCommand command) {
        botOwnerAuthorizer.authorize(command.requester(), "add");
        Instant now = clock.instant();
        boolean added = allowedGuildPort.saveIfAbsent(AllowedGuild.allow(command.guildId(), now));
        if (guildAllowlistConfigPort.isEnabled()) {
            // 봇 주인이 직접 정하기 시작했으므로, 나중에 모두 빼도 처음 켠 것으로 보고 다시 채우지 않는다 (ADR 0083).
            allowlistSeedPort.markSeeded(now);
        }
        auditPort.record(AuditEvent.success("allowlist.added").by(command.requester())
                .with("guild", command.guildId().value())
                .with("changed", added));
        return added;
    }
}
