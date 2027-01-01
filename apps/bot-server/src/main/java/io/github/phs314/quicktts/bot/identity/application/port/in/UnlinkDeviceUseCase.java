package io.github.phs314.quicktts.bot.identity.application.port.in;

import io.github.phs314.quicktts.bot.identity.application.port.in.command.UnlinkDeviceCommand;

public interface UnlinkDeviceUseCase {

    /** 그 사용자의 기기가 아니거나 이미 해제됐으면 false. */
    boolean unlink(UnlinkDeviceCommand command);
}
