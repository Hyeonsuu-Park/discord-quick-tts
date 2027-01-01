package io.github.phs314.quicktts.bot.shared.adapter.in.web;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * @param requestsPerMinute      디스코드 사용자마다 센다
 * @param registrationsPerMinute 토큰이 없는 요청이라 보낸 곳(IP)마다 센다
 */
@Validated
@ConfigurationProperties("quicktts.rate-limit")
public record RateLimitProperties(
        @DefaultValue("60") @Positive int requestsPerMinute,
        @DefaultValue("10") @Positive int registrationsPerMinute) {
}
