package io.github.phs314.quicktts.bot.guild.application.port.in.query;

import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;

public record GetAllowlistQuery(DiscordUserId requester) {
}
