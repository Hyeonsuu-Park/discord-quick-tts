package io.github.phs314.quicktts.bot.guild.application.port.in.command;

import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;

public record LeaveNotAllowedGuildCommand(GuildId guildId) {
}
