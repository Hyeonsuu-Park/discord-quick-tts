package io.github.phs314.quicktts.bot.guild.domain;

import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.time.Instant;
import java.util.Objects;

public class AllowedGuild {

    private final GuildId guildId;
    private final Instant allowedAt;

    private AllowedGuild(GuildId guildId, Instant allowedAt) {
        this.guildId = Objects.requireNonNull(guildId);
        this.allowedAt = Objects.requireNonNull(allowedAt);
    }

    public static AllowedGuild allow(GuildId guildId, Instant now) {
        return new AllowedGuild(guildId, now);
    }

    public static AllowedGuild restore(GuildId guildId, Instant allowedAt) {
        return new AllowedGuild(guildId, allowedAt);
    }

    public GuildId guildId() {
        return guildId;
    }

    public Instant allowedAt() {
        return allowedAt;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof AllowedGuild other && guildId.equals(other.guildId);
    }

    @Override
    public int hashCode() {
        return guildId.hashCode();
    }

    @Override
    public String toString() {
        return "AllowedGuild[" + guildId.value() + "]";
    }
}
