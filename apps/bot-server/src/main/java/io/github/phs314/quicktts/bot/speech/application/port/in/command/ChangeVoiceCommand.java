package io.github.phs314.quicktts.bot.speech.application.port.in.command;

import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceId;

public record ChangeVoiceCommand(DiscordUserId user, VoiceId voiceId) {
}
