package io.github.phs314.quicktts.bot.speech.application.port.in.command;

import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;

public record LeaveEmptyVoiceChannelCommand(GuildId guildId) {
}
