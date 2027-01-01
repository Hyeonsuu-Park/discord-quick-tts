package io.github.phs314.quicktts.bot.identity.application.port.in.dto;

import io.github.phs314.quicktts.bot.identity.domain.Device;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceId;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import java.time.Instant;

/**
 * @param needsLastUsedUpdate 참이면 부른 쪽이 {@code MarkDeviceUsedUseCase} 를 부른다
 */
public record AuthenticatedDeviceDto(DeviceId deviceId, DiscordUserId userId, boolean needsLastUsedUpdate) {

    public static AuthenticatedDeviceDto of(Device device, Instant now) {
        return new AuthenticatedDeviceDto(device.id(), device.userId(), device.needsLastUsedUpdate(now));
    }
}
