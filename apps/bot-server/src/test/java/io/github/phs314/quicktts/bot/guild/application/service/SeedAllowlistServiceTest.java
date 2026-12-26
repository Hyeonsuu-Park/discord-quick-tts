package io.github.phs314.quicktts.bot.guild.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.phs314.quicktts.bot.guild.application.port.out.FakeAllowedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.FakeAllowlistSeedPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.FakeGuildAllowlistConfigPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.FakeJoinedGuildPort;
import io.github.phs314.quicktts.bot.guild.domain.AllowedGuild;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class SeedAllowlistServiceTest {

    private static final Instant NOW = Instant.parse("2026-10-11T00:00:00Z");
    private static final GuildId MINE = new GuildId(1L);
    private static final GuildId STRANGER = new GuildId(3L);

    private final FakeAllowedGuildPort allowedGuilds = new FakeAllowedGuildPort();
    private final FakeAllowlistSeedPort seed = new FakeAllowlistSeedPort();
    private final FakeJoinedGuildPort joinedGuilds = new FakeJoinedGuildPort(MINE, STRANGER);
    private final FakeGuildAllowlistConfigPort setting = new FakeGuildAllowlistConfigPort();
    private final SeedAllowlistService service = new SeedAllowlistService(
            allowedGuilds, seed, joinedGuilds, setting, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void 허용_목록이_비어_있으면_지금_있는_서버를_모두_허용한다() {
        service.seedIfNeeded();

        assertThat(allowedGuilds.findAll()).extracting(AllowedGuild::guildId).containsExactly(MINE, STRANGER);
        assertThat(joinedGuilds.left()).isEmpty();
        assertThat(seed.isSeeded()).isTrue();
    }

    @Test
    void 허용_목록이_있으면_다시_채우지_않는다() {
        allowedGuilds.saveIfAbsent(AllowedGuild.allow(MINE, NOW));

        service.seedIfNeeded();

        assertThat(allowedGuilds.findAll()).containsExactly(AllowedGuild.allow(MINE, NOW));
        assertThat(seed.isSeeded()).isTrue();
    }

    @Test
    void 채운_뒤_봇_주인이_모두_빼면_다시_채우지_않는다() {
        service.seedIfNeeded();
        allowedGuilds.delete(MINE);
        allowedGuilds.delete(STRANGER);

        service.seedIfNeeded();

        assertThat(allowedGuilds.findAll()).isEmpty();
    }

    @Test
    void 봇이_아무_서버에도_없으면_다음에_켤_때_채운다() {
        FakeJoinedGuildPort nowhere = new FakeJoinedGuildPort();
        SeedAllowlistService fresh = new SeedAllowlistService(
                allowedGuilds, seed, nowhere, setting, Clock.fixed(NOW, ZoneOffset.UTC));
        fresh.seedIfNeeded();
        assertThat(seed.isSeeded()).isFalse();

        nowhere.join(MINE);
        fresh.seedIfNeeded();

        assertThat(allowedGuilds.findAll()).extracting(AllowedGuild::guildId).containsExactly(MINE);
    }

    @Test
    void 허용_목록이_꺼져_있으면_채우지_않는다() {
        setting.setEnabled(false);

        service.seedIfNeeded();

        assertThat(allowedGuilds.findAll()).isEmpty();
        assertThat(seed.isSeeded()).isFalse();
    }
}
