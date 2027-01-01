package io.github.phs314.quicktts.bot.guild.application.service;

import io.github.phs314.quicktts.bot.guild.application.port.in.SeedAllowlistUseCase;
import io.github.phs314.quicktts.bot.guild.application.port.out.AllowedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.AllowlistSeedPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.GuildAllowlistConfigPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.JoinedGuildPort;
import io.github.phs314.quicktts.bot.guild.domain.AllowedGuild;
import io.github.phs314.quicktts.bot.guild.domain.vo.GuildAllowlist;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SeedAllowlistService implements SeedAllowlistUseCase {

    private final AllowedGuildPort allowedGuildPort;
    private final AllowlistSeedPort allowlistSeedPort;
    private final JoinedGuildPort joinedGuildPort;
    private final GuildAllowlistConfigPort guildAllowlistConfigPort;
    private final Clock clock;

    /**
     * 한 트랜잭션으로 넣는다. 일부만 남으면 다음에 켤 때 목록이 비어 있지 않아서 나머지 디스코드 서버에서 나가게 된다.
     * 봇이 아무 디스코드 서버에도 없으면 아직 채우지 않은 것으로 남긴다.
     */
    @Override
    @Transactional
    public void seedIfNeeded() {
        if (!guildAllowlistConfigPort.isEnabled() || allowlistSeedPort.isSeeded()) {
            return;
        }
        Instant now = clock.instant();
        if (currentAllowlist().needsSeeding(false)) {
            List<GuildId> joined = joinedGuildPort.joinedGuilds();
            if (joined.isEmpty()) {
                return;
            }
            allowedGuildPort.saveAll(joined.stream().map(guildId -> AllowedGuild.allow(guildId, now)).toList());
        }
        allowlistSeedPort.markSeeded(now);
    }

    private GuildAllowlist currentAllowlist() {
        return new GuildAllowlist(guildAllowlistConfigPort.isEnabled(),
                allowedGuildPort.findAll().stream().map(AllowedGuild::guildId).collect(Collectors.toSet()));
    }
}
