package io.github.phs314.quicktts.bot.identity.application.port.in.command;

import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;

public record IssuePairingCodeCommand(DiscordUserId userId) {
}
