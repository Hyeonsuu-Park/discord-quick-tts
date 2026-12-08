package io.github.phs314.quicktts.bot.identity.application.service;

import io.github.phs314.quicktts.bot.identity.application.port.in.UnlinkDeviceUseCase;
import io.github.phs314.quicktts.bot.identity.application.port.in.command.UnlinkDeviceCommand;
import io.github.phs314.quicktts.bot.identity.application.port.out.DevicePort;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UnlinkDeviceService implements UnlinkDeviceUseCase {

    private final DevicePort devicePort;
    private final AuditPort auditPort;

    @Override
    @Transactional
    public boolean unlink(UnlinkDeviceCommand command) {
        // 다른 사람의 기기는 있는지도 알려 주지 않고 없는 기기처럼 다룬다.
        boolean unlinked = devicePort.findById(command.deviceId())
                .filter(device -> device.belongsTo(command.userId()))
                .map(device -> devicePort.delete(device.id()))
                .orElse(false);
        if (unlinked) {
            auditPort.record(AuditEvent.success("device.unlinked").by(command.userId())
                    .with("device", command.deviceId().value())
                    .with("count", 1));
        }
        return unlinked;
    }
}
