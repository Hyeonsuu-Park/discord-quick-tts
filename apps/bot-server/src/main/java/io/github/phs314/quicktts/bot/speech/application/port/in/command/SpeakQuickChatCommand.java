package io.github.phs314.quicktts.bot.speech.application.port.in.command;

import io.github.phs314.quicktts.bot.speech.domain.vo.QuickChatMessage;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;

public record SpeakQuickChatCommand(DiscordUserId author, QuickChatMessage message) {
}
