package io.github.phs314.quicktts.bot.identity.application.service;

import io.github.phs314.quicktts.bot.identity.application.port.in.UnlinkAllDevicesUseCase;
import io.github.phs314.quicktts.bot.identity.application.port.in.command.UnlinkAllDevicesCommand;
import io.github.phs314.quicktts.bot.identity.application.port.out.DevicePort;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UnlinkAllDevicesService implements UnlinkAllDevicesUseCase {

    private final DevicePort devicePort;
    private final AuditPort auditPort;

    @Override
    @Transactional
    public int unlinkAll(UnlinkAllDevicesCommand command) {
        int unlinked = devicePort.deleteAllByUserId(command.userId());
        auditPort.record(AuditEvent.success("device.unlinked").by(command.userId())
                .with("device", "*")
                .with("count", unlinked));
        return unlinked;
    }
}
