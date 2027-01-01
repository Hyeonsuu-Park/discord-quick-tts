package io.github.phs314.quicktts.bot.identity.application.port.in.command;

import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceId;

public record MarkDeviceUsedCommand(DeviceId deviceId) {
}
