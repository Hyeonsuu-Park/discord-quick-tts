package io.github.phs314.quicktts.bot.speech.application.port.in.query;

import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;

public record FindCurrentUserVoiceChannelQuery(DiscordUserId user) {
}
