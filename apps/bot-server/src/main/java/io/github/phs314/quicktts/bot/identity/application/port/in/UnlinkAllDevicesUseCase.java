package io.github.phs314.quicktts.bot.identity.application.port.in;

import io.github.phs314.quicktts.bot.identity.application.port.in.command.UnlinkAllDevicesCommand;

public interface UnlinkAllDevicesUseCase {

    /** 해제한 기기 수를 돌려준다. */
    int unlinkAll(UnlinkAllDevicesCommand command);
}
