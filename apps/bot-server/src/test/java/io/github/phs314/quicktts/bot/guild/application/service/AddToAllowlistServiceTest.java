package io.github.phs314.quicktts.bot.guild.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.phs314.quicktts.bot.guild.application.port.in.command.AddToAllowlistCommand;
import io.github.phs314.quicktts.bot.guild.application.port.out.FakeAllowedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.support.BotOwnerAuthorizer;
import io.github.phs314.quicktts.bot.guild.domain.AllowedGuild;
import io.github.phs314.quicktts.bot.guild.domain.NotBotOwnerException;
import io.github.phs314.quicktts.bot.guild.domain.vo.BotOwner;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.FakeAuditPort;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class AddToAllowlistServiceTest {

    private static final Instant NOW = Instant.parse("2026-10-11T00:00:00Z");
    private static final DiscordUserId OWNER = new DiscordUserId(100L);
    private static final DiscordUserId SOMEONE = new DiscordUserId(200L);
    private static final GuildId FRIEND = new GuildId(2L);

    private final FakeAllowedGuildPort allowedGuilds = new FakeAllowedGuildPort();
    private final FakeAuditPort audit = new FakeAuditPort();
    private final AddToAllowlistService service =
            new AddToAllowlistService(new BotOwnerAuthorizer(() -> new BotOwner(OWNER), audit), allowedGuilds,
                    Clock.fixed(NOW, ZoneOffset.UTC), audit);

    @Test
    void 봇_주인은_서버를_넣을_수_있고_이미_있으면_false() {
        assertThat(service.add(new AddToAllowlistCommand(OWNER, FRIEND))).isTrue();
        assertThat(service.add(new AddToAllowlistCommand(OWNER, FRIEND))).isFalse();

        assertThat(allowedGuilds.findAll()).containsExactly(AllowedGuild.allow(FRIEND, NOW));
        assertThat(audit.recorded()).containsExactly(
                AuditEvent.success("allowlist.added").by(OWNER).with("guild", 2L).with("changed", true),
                AuditEvent.success("allowlist.added").by(OWNER).with("guild", 2L).with("changed", false));
    }

    @Test
    void 봇_주인이_아니면_넣을_수_없다() {
        assertThatThrownBy(() -> service.add(new AddToAllowlistCommand(SOMEONE, FRIEND)))
                .isInstanceOf(NotBotOwnerException.class);
        assertThat(allowedGuilds.findAll()).isEmpty();
        assertThat(audit.recorded()).containsExactly(
                AuditEvent.denied("allowlist.denied").by(SOMEONE).with("operation", "add"));
    }
}
