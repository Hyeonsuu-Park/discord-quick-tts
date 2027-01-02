package io.github.phs314.quicktts.bot.guild.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.phs314.quicktts.bot.guild.application.port.out.FakeAllowedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.FakeAllowlistSeedPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.FakeGuildAllowlistConfigPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.FakeJoinedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.support.GuildLeaver;
import io.github.phs314.quicktts.bot.guild.domain.AllowedGuild;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.FakeAuditPort;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class LeaveAllNotAllowedGuildsServiceTest {

    private static final Instant NOW = Instant.parse("2026-10-11T00:00:00Z");
    private static final GuildId MINE = new GuildId(1L);
    private static final GuildId STRANGER = new GuildId(3L);

    private final FakeAllowedGuildPort allowedGuilds = new FakeAllowedGuildPort();
    private final FakeAllowlistSeedPort seed = new FakeAllowlistSeedPort();
    private final FakeJoinedGuildPort joinedGuilds = new FakeJoinedGuildPort(MINE, STRANGER);
    private final FakeGuildAllowlistConfigPort setting = new FakeGuildAllowlistConfigPort();
    private final FakeAuditPort audit = new FakeAuditPort();
    private final LeaveAllNotAllowedGuildsService service =
            new LeaveAllNotAllowedGuildsService(allowedGuilds, seed, joinedGuilds, setting, new GuildLeaver(joinedGuilds, audit));

    @Test
    void 켜질_때_꺼져_있는_동안_초대된_서버에서_나간다() {
        allowedGuilds.saveIfAbsent(AllowedGuild.allow(MINE, NOW));

        service.leaveAllNotAllowed();

        assertThat(joinedGuilds.left()).containsExactly(STRANGER);
        assertThat(joinedGuilds.joinedGuilds()).containsExactly(MINE);
    }

    @Test
    void 채우기_전에는_켜질_때_아무_데서도_나가지_않는다() {
        service.leaveAllNotAllowed();

        assertThat(joinedGuilds.left()).isEmpty();
        assertThat(allowedGuilds.findAll()).isEmpty();
    }

    @Test
    void 채운_뒤_봇_주인이_모두_빼면_모든_서버에서_나간다() {
        seed.markSeeded(NOW);

        service.leaveAllNotAllowed();

        assertThat(joinedGuilds.left()).containsExactly(MINE, STRANGER);
    }

    @Test
    void 나가지_못한_서버는_다음_번에_다시_나간다() {
        allowedGuilds.saveIfAbsent(AllowedGuild.allow(MINE, NOW));
        joinedGuilds.setFailing(true);
        service.leaveAllNotAllowed();
        assertThat(joinedGuilds.left()).isEmpty();

        joinedGuilds.setFailing(false);
        service.leaveAllNotAllowed();
        service.leaveAllNotAllowed();

        assertThat(joinedGuilds.left()).containsExactly(STRANGER);
        assertThat(audit.recorded()).extracting(AuditEvent::event).containsExactly("guild.leave-failed", "guild.left");
    }

    @Test
    void 확인하는_사이에_허용하고_초대한_서버에서는_나가지_않는다() {
        GuildId invited = new GuildId(4L);
        FakeAllowedGuildPort allowedWhileChecking = new FakeAllowedGuildPort() {
            @Override
            public List<AllowedGuild> findAll() {
                List<AllowedGuild> before = super.findAll();
                saveIfAbsent(AllowedGuild.allow(invited, NOW));
                joinedGuilds.join(invited);
                return before;
            }
        };
        allowedWhileChecking.saveIfAbsent(AllowedGuild.allow(MINE, NOW));

        new LeaveAllNotAllowedGuildsService(allowedWhileChecking, seed, joinedGuilds, setting,
                new GuildLeaver(joinedGuilds, audit)).leaveAllNotAllowed();

        assertThat(joinedGuilds.left()).containsExactly(STRANGER);
    }

    @Test
    void 확인하는_사이에_처음_채워져도_봇_주인이_모두_뺀_것으로_보고_나가지_않는다() {
        FakeAllowedGuildPort seededWhileChecking = new FakeAllowedGuildPort() {
            @Override
            public List<AllowedGuild> findAll() {
                List<AllowedGuild> before = super.findAll();
                saveAll(List.of(AllowedGuild.allow(MINE, NOW), AllowedGuild.allow(STRANGER, NOW)));
                seed.markSeeded(NOW);
                return before;
            }
        };

        new LeaveAllNotAllowedGuildsService(seededWhileChecking, seed, joinedGuilds, setting,
                new GuildLeaver(joinedGuilds, audit)).leaveAllNotAllowed();

        assertThat(joinedGuilds.left()).isEmpty();
    }

    @Test
    void 허용_목록이_꺼져_있으면_어디든_남는다() {
        setting.setEnabled(false);
        allowedGuilds.saveIfAbsent(AllowedGuild.allow(MINE, NOW));

        service.leaveAllNotAllowed();

        assertThat(joinedGuilds.left()).isEmpty();
    }
}
