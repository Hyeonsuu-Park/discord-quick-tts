package io.github.phs314.quicktts.bot.guild.application.service;

import io.github.phs314.quicktts.bot.guild.application.port.in.LeaveAllNotAllowedGuildsUseCase;
import io.github.phs314.quicktts.bot.guild.application.port.out.AllowedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.AllowlistSeedPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.GuildAllowlistConfigPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.JoinedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.support.GuildLeaver;
import io.github.phs314.quicktts.bot.guild.domain.AllowedGuild;
import io.github.phs314.quicktts.bot.guild.domain.vo.GuildAllowlist;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LeaveAllNotAllowedGuildsService implements LeaveAllNotAllowedGuildsUseCase {

    private final AllowedGuildPort allowedGuildPort;
    private final AllowlistSeedPort allowlistSeedPort;
    private final JoinedGuildPort joinedGuildPort;
    private final GuildAllowlistConfigPort guildAllowlistConfigPort;
    private final GuildLeaver guildLeaver;

    @Override
    public void leaveAllNotAllowed() {
        // 들어가 있는 서버를 먼저 본다. 허용 목록을 먼저 읽으면, 그 사이에 허용하고 초대한 서버를 허용되지 않은 곳으로 잘못 본다.
        List<GuildId> joined = joinedGuildPort.joinedGuilds();
        // 채웠는지를 목록보다 먼저 본다. 나중에 보면, 그 사이에 처음 채운 것을 봇 주인이 모두 뺀 것으로 잘못 보고 모든 서버에서 나간다.
        boolean seeded = allowlistSeedPort.isSeeded();
        GuildAllowlist allowlist = currentAllowlist();
        if (allowlist.needsSeeding(seeded)) {
            return;
        }
        allowlist.notAllowed(joined).forEach(guildLeaver::leaveNotAllowed);
    }

    private GuildAllowlist currentAllowlist() {
        return new GuildAllowlist(guildAllowlistConfigPort.isEnabled(),
                allowedGuildPort.findAll().stream().map(AllowedGuild::guildId).collect(Collectors.toSet()));
    }
}
