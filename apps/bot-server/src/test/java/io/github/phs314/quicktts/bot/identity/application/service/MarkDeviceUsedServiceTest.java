package io.github.phs314.quicktts.bot.identity.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.phs314.quicktts.bot.identity.application.port.in.command.MarkDeviceUsedCommand;
import io.github.phs314.quicktts.bot.identity.application.port.out.FakeDevicePort;
import io.github.phs314.quicktts.bot.identity.domain.Device;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceId;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceName;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceToken;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class MarkDeviceUsedServiceTest {

    private static final DiscordUserId USER = new DiscordUserId(42L);
    private static final Instant NOW = Instant.parse("2026-10-05T00:00:00Z");

    private final FakeDevicePort devices = new FakeDevicePort();

    @Test
    void 쓴_기기의_마지막_사용_시각을_적는다() {
        Device device = registered();
        Instant later = NOW.plus(Duration.ofDays(3));

        serviceAt(later).markUsed(new MarkDeviceUsedCommand(device.id()));

        assertThat(devices.findById(device.id()).orElseThrow().lastUsedAt()).contains(later);
    }

    @Test
    void 마지막_사용_시각은_한_시간에_한_번만_고친다() {
        Device device = registered();
        serviceAt(NOW).markUsed(new MarkDeviceUsedCommand(device.id()));

        serviceAt(NOW.plus(Duration.ofMinutes(59))).markUsed(new MarkDeviceUsedCommand(device.id()));
        assertThat(devices.findById(device.id()).orElseThrow().lastUsedAt()).contains(NOW);

        Instant anHourLater = NOW.plus(Duration.ofHours(1));
        serviceAt(anHourLater).markUsed(new MarkDeviceUsedCommand(device.id()));
        assertThat(devices.findById(device.id()).orElseThrow().lastUsedAt()).contains(anHourLater);
    }

    @Test
    void 그_사이_해제된_기기면_아무것도_하지_않는다() {
        serviceAt(NOW).markUsed(new MarkDeviceUsedCommand(DeviceId.generate()));

        assertThat(devices.saved()).isEmpty();
    }

    private Device registered() {
        DeviceToken token = devices.registered(USER, new DeviceName("현수-PC"), NOW);
        return devices.findByTokenHash(token.hash()).orElseThrow();
    }

    private MarkDeviceUsedService serviceAt(Instant now) {
        return new MarkDeviceUsedService(devices, Clock.fixed(now, ZoneOffset.UTC));
    }
}
