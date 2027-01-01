package io.github.phs314.quicktts.bot.identity.application.port.in;

import io.github.phs314.quicktts.bot.identity.application.port.in.command.MarkDeviceUsedCommand;

public interface MarkDeviceUsedUseCase {

    /** 그 사이 해제된 기기거나 이미 한 시간 안에 적었으면 아무것도 하지 않는다. */
    void markUsed(MarkDeviceUsedCommand command);
}
