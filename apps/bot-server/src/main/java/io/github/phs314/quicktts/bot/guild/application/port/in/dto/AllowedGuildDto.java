package io.github.phs314.quicktts.bot.guild.application.port.in.dto;

import io.github.phs314.quicktts.bot.guild.domain.AllowedGuild;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.time.Instant;

public record AllowedGuildDto(GuildId guildId, Instant allowedAt) {

    public static AllowedGuildDto from(AllowedGuild allowedGuild) {
        return new AllowedGuildDto(allowedGuild.guildId(), allowedGuild.allowedAt());
    }
}
