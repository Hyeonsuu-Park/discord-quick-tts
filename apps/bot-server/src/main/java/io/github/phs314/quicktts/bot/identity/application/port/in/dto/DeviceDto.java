package io.github.phs314.quicktts.bot.identity.application.port.in.dto;

import io.github.phs314.quicktts.bot.identity.domain.Device;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceId;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceName;
import java.time.Instant;
import java.util.Optional;

/**
 * 기기 토큰 해시처럼 바깥에 보일 필요 없는 값은 담지 않는다.
 *
 * @param lastUsedAt 1시간 단위. 아직 안 썼으면 비어 있다
 */
public record DeviceDto(DeviceId id, DeviceName name, Instant registeredAt, Optional<Instant> lastUsedAt) {

    public static DeviceDto from(Device device) {
        return new DeviceDto(device.id(), device.name(), device.registeredAt(), device.lastUsedAt());
    }
}
