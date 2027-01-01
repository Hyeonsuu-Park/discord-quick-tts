package io.github.phs314.quicktts.bot.settings.application.port.in.query;

import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;

public record GetUserSettingsQuery(DiscordUserId user) {
}
