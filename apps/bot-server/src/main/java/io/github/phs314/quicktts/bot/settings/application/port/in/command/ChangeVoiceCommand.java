package io.github.phs314.quicktts.bot.settings.application.port.in.command;

import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import io.github.phs314.quicktts.bot.shared.domain.vo.VoiceId;

public record ChangeVoiceCommand(DiscordUserId user, VoiceId voiceId) {
}
