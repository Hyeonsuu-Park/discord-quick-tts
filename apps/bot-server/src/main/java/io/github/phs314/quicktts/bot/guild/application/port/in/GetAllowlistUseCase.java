package io.github.phs314.quicktts.bot.guild.application.port.in;

import io.github.phs314.quicktts.bot.guild.application.port.in.dto.GuildAllowlistDto;
import io.github.phs314.quicktts.bot.guild.application.port.in.query.GetAllowlistQuery;

/**
 * 봇 주인이 아니면 {@link io.github.phs314.quicktts.bot.guild.domain.NotBotOwnerException} 을 던진다.
 */
public interface GetAllowlistUseCase {

    GuildAllowlistDto getAllowlist(GetAllowlistQuery query);
}
