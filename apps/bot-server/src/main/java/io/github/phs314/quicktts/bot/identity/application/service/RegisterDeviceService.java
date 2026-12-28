package io.github.phs314.quicktts.bot.identity.application.service;

import io.github.phs314.quicktts.bot.identity.application.port.in.RegisterDeviceUseCase;
import io.github.phs314.quicktts.bot.identity.application.port.in.command.RegisterDeviceCommand;
import io.github.phs314.quicktts.bot.identity.application.port.out.DevicePort;
import io.github.phs314.quicktts.bot.identity.application.port.out.PairingPort;
import io.github.phs314.quicktts.bot.identity.domain.Device;
import io.github.phs314.quicktts.bot.identity.domain.InvalidPairingCodeException;
import io.github.phs314.quicktts.bot.identity.domain.Pairing;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceToken;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import java.time.Clock;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegisterDeviceService implements RegisterDeviceUseCase {

    private final PairingPort pairingPort;
    private final DevicePort devicePort;
    private final Clock clock;
    private final AuditPort auditPort;

    @Override
    @Transactional
    public DeviceToken register(RegisterDeviceCommand command) {
        Instant now = clock.instant();
        DiscordUserId userId = redeem(command, now);

        DeviceToken token = DeviceToken.generate();
        Device device = Device.register(token, userId, command.name(), now);
        devicePort.save(device);
        auditPort.record(AuditEvent.success("device.registered").by(userId)
                .with("device", device.id().value())
                .with("device-name", device.name().value()));
        return token;
    }

    private DiscordUserId redeem(RegisterDeviceCommand command, Instant now) {
        try {
            Pairing pairing = pairingPort.findAndDelete(command.code()).orElseThrow(InvalidPairingCodeException::new);
            return pairing.redeem(now);
        } catch (InvalidPairingCodeException e) {
            // 누가 보냈는지 모르므로 행위자는 비워 두고, 보낸 곳 IP 는 어댑터가 붙인다.
            auditPort.record(AuditEvent.failure("device.registration-rejected").with("reason", "invalid-pairing-code"));
            throw e;
        }
    }
}
