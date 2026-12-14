package io.github.phs314.quicktts.bot.identity.application.service;

import io.github.phs314.quicktts.bot.identity.application.port.in.AuthenticateDeviceUseCase;
import io.github.phs314.quicktts.bot.identity.application.port.in.dto.AuthenticatedDeviceDto;
import io.github.phs314.quicktts.bot.identity.application.port.in.query.AuthenticateDeviceQuery;
import io.github.phs314.quicktts.bot.identity.application.port.out.DevicePort;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceToken;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceTokenHash;
import java.time.Clock;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticateDeviceService implements AuthenticateDeviceUseCase {

    private final DevicePort devicePort;
    private final Clock clock;

    @Override
    public Optional<AuthenticatedDeviceDto> authenticate(AuthenticateDeviceQuery query) {
        String rawDeviceToken = query.rawDeviceToken();
        if (rawDeviceToken == null || rawDeviceToken.isBlank()) {
            return Optional.empty();
        }
        DeviceTokenHash tokenHash = new DeviceToken(rawDeviceToken).hash();
        return devicePort.findByTokenHash(tokenHash).map(device -> AuthenticatedDeviceDto.of(device, clock.instant()));
    }
}
