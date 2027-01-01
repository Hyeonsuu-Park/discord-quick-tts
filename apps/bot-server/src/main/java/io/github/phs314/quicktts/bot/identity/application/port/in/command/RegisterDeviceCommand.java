package io.github.phs314.quicktts.bot.identity.application.port.in.command;

import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceName;
import io.github.phs314.quicktts.bot.identity.domain.vo.PairingCode;

public record RegisterDeviceCommand(PairingCode code, DeviceName name) {
}
