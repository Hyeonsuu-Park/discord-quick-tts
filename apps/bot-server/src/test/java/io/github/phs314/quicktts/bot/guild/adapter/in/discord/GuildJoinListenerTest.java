package io.github.phs314.quicktts.bot.guild.adapter.in.discord;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.phs314.quicktts.bot.guild.application.port.out.FakeAllowedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.FakeAllowlistSeedPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.FakeGuildAllowlistConfigPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.FakeJoinedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.service.LeaveAllNotAllowedGuildsService;
import io.github.phs314.quicktts.bot.guild.application.service.LeaveNotAllowedGuildService;
import io.github.phs314.quicktts.bot.guild.application.service.SeedAllowlistService;
import io.github.phs314.quicktts.bot.guild.application.support.GuildLeaver;
import io.github.phs314.quicktts.bot.guild.domain.AllowedGuild;
import io.github.phs314.quicktts.bot.shared.application.port.out.FakeAuditPort;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import net.dv8tion.jda.api.events.guild.GuildJoinEvent;
import org.junit.jupiter.api.Test;

/** 초대받았을 때 처음 채우기와 나가기가 이어지는 순서를 보려고 진짜 서비스를 쓴다. */
class GuildJoinListenerTest {

    private static final Instant NOW = Instant.parse("2026-10-11T00:00:00Z");
    private static final GuildId FIRST = new GuildId(1L);
    private static final GuildId STRANGER = new GuildId(3L);

    private final FakeAllowedGuildPort allowedGuilds = new FakeAllowedGuildPort();
    private final FakeAllowlistSeedPort seed = new FakeAllowlistSeedPort();
    private final FakeJoinedGuildPort joinedGuilds = new FakeJoinedGuildPort();
    private final FakeGuildAllowlistConfigPort setting = new FakeGuildAllowlistConfigPort();
    private final GuildLeaver guildLeaver = new GuildLeaver(joinedGuilds, new FakeAuditPort());
    private final GuildJoinListener listener = new GuildJoinListener(
            new SeedAllowlistService(allowedGuilds, seed, joinedGuilds, setting, Clock.fixed(NOW, ZoneOffset.UTC)),
            new LeaveAllNotAllowedGuildsService(allowedGuilds, seed, joinedGuilds, setting, guildLeaver),
            new LeaveNotAllowedGuildService(allowedGuilds, setting, guildLeaver));

    @Test
    void 새로_설치한_봇은_처음_초대된_서버를_허용하고_남는다() {
        listener.leaveNotAllowedGuildsOnStartup();

        invite(FIRST);

        assertThat(joinedGuilds.joinedGuilds()).containsExactly(FIRST);
        assertThat(allowedGuilds.findAll()).extracting(AllowedGuild::guildId).containsExactly(FIRST);
    }

    @Test
    void 처음_채운_뒤_모르는_서버에_초대되면_나간다() {
        invite(FIRST);

        invite(STRANGER);

        assertThat(joinedGuilds.left()).containsExactly(STRANGER);
        assertThat(allowedGuilds.findAll()).extracting(AllowedGuild::guildId).containsExactly(FIRST);
    }

    @Test
    void 봇_주인이_모두_뺀_뒤_초대되면_다시_채우지_않고_나간다() {
        seed.markSeeded(NOW);

        invite(STRANGER);

        assertThat(joinedGuilds.left()).containsExactly(STRANGER);
        assertThat(allowedGuilds.findAll()).isEmpty();
    }

    private void invite(GuildId guildId) {
        joinedGuilds.join(guildId);
        GuildJoinEvent event = mock(GuildJoinEvent.class, RETURNS_DEEP_STUBS);
        when(event.getGuild().getIdLong()).thenReturn(guildId.value());
        listener.onGuildJoin(event);
    }
}
