package io.github.phs314.quicktts.bot.guild.adapter.out.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * @param enabled 누구나 초대할 수 있게 공개할 때 끈다
 */
@ConfigurationProperties("quicktts.guild-allowlist")
public record GuildAllowlistProperties(@DefaultValue("true") boolean enabled) {
}
