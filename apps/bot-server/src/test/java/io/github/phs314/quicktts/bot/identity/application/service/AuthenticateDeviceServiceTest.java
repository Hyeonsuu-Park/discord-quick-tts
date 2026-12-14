package io.github.phs314.quicktts.bot.identity.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.phs314.quicktts.bot.identity.application.port.in.dto.AuthenticatedDeviceDto;
import io.github.phs314.quicktts.bot.identity.application.port.in.query.AuthenticateDeviceQuery;
import io.github.phs314.quicktts.bot.identity.application.port.out.FakeDevicePort;
import io.github.phs314.quicktts.bot.identity.domain.Device;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceName;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceToken;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class AuthenticateDeviceServiceTest {

    private static final DiscordUserId USER = new DiscordUserId(42L);
    private static final Instant NOW = Instant.parse("2026-10-05T00:00:00Z");

    private final FakeDevicePort devices = new FakeDevicePort();

    @Test
    void 등록된_기기_토큰은_그_기기를_연결한_사용자로_인증된다() {
        DeviceToken token = devices.registered(USER, new DeviceName("현수-PC"), NOW);
        Device device = devices.findByTokenHash(token.hash()).orElseThrow();

        assertThat(serviceAt(NOW).authenticate(new AuthenticateDeviceQuery(token.value())))
                .contains(new AuthenticatedDeviceDto(device.id(), USER, true));
    }

    @Test
    void 등록되지_않은_토큰은_인증되지_않는다() {
        assertThat(serviceAt(NOW).authenticate(new AuthenticateDeviceQuery(DeviceToken.generate().value()))).isEmpty();
    }

    @Test
    void 빈_토큰은_인증되지_않는다() {
        assertThat(serviceAt(NOW).authenticate(new AuthenticateDeviceQuery(null))).isEmpty();
        assertThat(serviceAt(NOW).authenticate(new AuthenticateDeviceQuery(" "))).isEmpty();
    }

    @Test
    void 인증은_조회라서_마지막_사용_시각을_적지_않는다() {
        DeviceToken token = devices.registered(USER, new DeviceName("현수-PC"), NOW);

        serviceAt(NOW.plus(Duration.ofDays(3))).authenticate(new AuthenticateDeviceQuery(token.value()));

        assertThat(devices.findByTokenHash(token.hash()).orElseThrow().lastUsedAt()).isEmpty();
    }

    @Test
    void 마지막_사용_시각을_적을_때가_됐는지_알려_준다() {
        DeviceToken token = devices.registered(USER, new DeviceName("현수-PC"), NOW);
        Device device = devices.findByTokenHash(token.hash()).orElseThrow();
        devices.updateLastUsedAt(device.id(), NOW);
        AuthenticateDeviceQuery query = new AuthenticateDeviceQuery(token.value());

        assertThat(serviceAt(NOW.plus(Duration.ofMinutes(59))).authenticate(query).orElseThrow().needsLastUsedUpdate())
                .isFalse();
        assertThat(serviceAt(NOW.plus(Duration.ofHours(1))).authenticate(query).orElseThrow().needsLastUsedUpdate())
                .isTrue();
    }

    private AuthenticateDeviceService serviceAt(Instant now) {
        return new AuthenticateDeviceService(devices, Clock.fixed(now, ZoneOffset.UTC));
    }
}
