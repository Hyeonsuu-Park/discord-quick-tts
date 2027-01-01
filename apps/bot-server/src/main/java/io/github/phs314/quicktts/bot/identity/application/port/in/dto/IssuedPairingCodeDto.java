package io.github.phs314.quicktts.bot.identity.application.port.in.dto;

import io.github.phs314.quicktts.bot.identity.domain.Pairing;
import io.github.phs314.quicktts.bot.identity.domain.vo.PairingCode;
import java.time.Duration;

public record IssuedPairingCodeDto(PairingCode code, Duration validFor) {

    public static IssuedPairingCodeDto from(Pairing pairing) {
        return new IssuedPairingCodeDto(pairing.code(), Pairing.VALID_FOR);
    }
}
