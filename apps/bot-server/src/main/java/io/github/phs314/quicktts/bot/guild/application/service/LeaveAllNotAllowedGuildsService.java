package io.github.phs314.quicktts.bot.guild.application.service;

import io.github.phs314.quicktts.bot.guild.application.port.in.LeaveAllNotAllowedGuildsUseCase;
import io.github.phs314.quicktts.bot.guild.application.port.out.AllowedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.GuildAllowlistConfigPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.JoinedGuildPort;
import io.github.phs314.quicktts.bot.guild.domain.AllowedGuild;
import io.github.phs314.quicktts.bot.guild.domain.vo.GuildAllowlist;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LeaveAllNotAllowedGuildsService implements LeaveAllNotAllowedGuildsUseCase {

    private final AllowedGuildPort allowedGuildPort;
    private final JoinedGuildPort joinedGuildPort;
    private final GuildAllowlistConfigPort guildAllowlistConfigPort;
    private final AuditPort auditPort;

    @Override
    public void leaveAllNotAllowed() {
        GuildAllowlist allowlist = currentAllowlist();
        if (allowlist.needsSeeding()) {
            return;
        }
        for (GuildId guildId : allowlist.notAllowed(joinedGuildPort.joinedGuilds())) {
            if (joinedGuildPort.leaveWithNotice(guildId)) {
                auditPort.record(AuditEvent.success("guild.left").with("guild", guildId.value()).with("reason", "not-allowed"));
            }
        }
    }

    private GuildAllowlist currentAllowlist() {
        return new GuildAllowlist(guildAllowlistConfigPort.isEnabled(),
                allowedGuildPort.findAll().stream().map(AllowedGuild::guildId).collect(Collectors.toSet()));
    }
}
