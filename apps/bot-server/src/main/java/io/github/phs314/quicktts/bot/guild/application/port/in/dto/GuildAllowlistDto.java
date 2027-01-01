package io.github.phs314.quicktts.bot.guild.application.port.in.dto;

import java.util.List;

/**
 * @param enabled 꺼져 있으면 목록과 상관없이 어느 디스코드 서버에나 들어간다
 * @param guilds  넣은 순서대로
 */
public record GuildAllowlistDto(boolean enabled, List<AllowedGuildDto> guilds) {
}
