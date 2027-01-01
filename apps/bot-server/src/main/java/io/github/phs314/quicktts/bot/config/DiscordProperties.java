package io.github.phs314.quicktts.bot.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("quicktts.discord")
public record DiscordProperties(
        @NotBlank(message = "DISCORD_TOKEN 이 비어 있습니다. 저장소의 .env 나 환경변수로 봇 토큰을 설정하세요.")
        String token) {
}
