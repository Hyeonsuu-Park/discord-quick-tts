package io.github.phs314.quicktts.bot.identity.application.service;

import io.github.phs314.quicktts.bot.identity.application.port.in.MarkDeviceUsedUseCase;
import io.github.phs314.quicktts.bot.identity.application.port.in.command.MarkDeviceUsedCommand;
import io.github.phs314.quicktts.bot.identity.application.port.out.DevicePort;
import io.github.phs314.quicktts.bot.identity.domain.Device;
import java.time.Clock;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MarkDeviceUsedService implements MarkDeviceUsedUseCase {

    private final DevicePort devicePort;
    private final Clock clock;

    /**
     * 적을지는 다시 읽은 기기로 정한다. 인증할 때 본 값만 믿으면, 같은 기기의 요청 여러 개가 함께 와도 모두 적는다.
     * 요청마다 쓰지 않고 {@link Device#LAST_USED_PRECISION} 에 한 번만 한 줄을 고친다 (ADR 0078).
     */
    @Override
    @Transactional
    public void markUsed(MarkDeviceUsedCommand command) {
        Instant now = clock.instant();
        devicePort.findById(command.deviceId())
                .filter(device -> device.needsLastUsedUpdate(now))
                .ifPresent(device -> devicePort.updateLastUsedAt(device.id(), now));
    }
}
