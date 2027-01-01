package io.github.phs314.quicktts.bot.identity.application.port.in.query;

import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;

public record GetDevicesQuery(DiscordUserId userId) {
}
