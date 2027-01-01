package io.github.phs314.quicktts.bot.guild.application.port.in.command;

import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;

public record AddToAllowlistCommand(DiscordUserId requester, GuildId guildId) {
}
