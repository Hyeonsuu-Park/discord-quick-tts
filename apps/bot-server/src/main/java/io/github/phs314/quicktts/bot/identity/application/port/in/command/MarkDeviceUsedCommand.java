package io.github.phs314.quicktts.bot.identity.application.port.in.command;

import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceId;

/**
 * @param deviceId 방금 인증된 기기
 */
public record MarkDeviceUsedCommand(DeviceId deviceId) {
}
