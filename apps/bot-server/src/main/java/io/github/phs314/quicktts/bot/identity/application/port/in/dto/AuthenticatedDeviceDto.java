package io.github.phs314.quicktts.bot.identity.application.port.in.dto;

import io.github.phs314.quicktts.bot.identity.domain.Device;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceId;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import java.time.Instant;

/**
 * 기기 토큰으로 알아낸 기기.
 *
 * @param deviceId            인증된 기기
 * @param userId              그 기기를 연결한 디스코드 사용자
 * @param needsLastUsedUpdate 마지막 사용 시각을 새로 적을 때가 됐는지 (ADR 0078). 참이면 부른 쪽이 {@code MarkDeviceUsedUseCase} 를 부른다
 */
public record AuthenticatedDeviceDto(DeviceId deviceId, DiscordUserId userId, boolean needsLastUsedUpdate) {

    public static AuthenticatedDeviceDto of(Device device, Instant now) {
        return new AuthenticatedDeviceDto(device.id(), device.userId(), device.needsLastUsedUpdate(now));
    }
}
