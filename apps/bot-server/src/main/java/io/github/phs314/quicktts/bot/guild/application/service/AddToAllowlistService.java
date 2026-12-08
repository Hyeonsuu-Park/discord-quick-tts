package io.github.phs314.quicktts.bot.guild.application.service;

import io.github.phs314.quicktts.bot.guild.application.port.in.AddToAllowlistUseCase;
import io.github.phs314.quicktts.bot.guild.application.port.in.command.AddToAllowlistCommand;
import io.github.phs314.quicktts.bot.guild.application.port.out.AllowedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.support.BotOwnerAuthorizer;
import io.github.phs314.quicktts.bot.guild.domain.AllowedGuild;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AddToAllowlistService implements AddToAllowlistUseCase {

    private final BotOwnerAuthorizer botOwnerAuthorizer;
    private final AllowedGuildPort allowedGuildPort;
    private final Clock clock;
    private final AuditPort auditPort;

    @Override
    @Transactional
    public boolean add(AddToAllowlistCommand command) {
        botOwnerAuthorizer.authorize(command.requester(), "add");
        boolean added = allowedGuildPort.saveIfAbsent(AllowedGuild.allow(command.guildId(), clock.instant()));
        auditPort.record(AuditEvent.success("allowlist.added").by(command.requester())
                .with("guild", command.guildId().value())
                .with("changed", added));
        return added;
    }
}
