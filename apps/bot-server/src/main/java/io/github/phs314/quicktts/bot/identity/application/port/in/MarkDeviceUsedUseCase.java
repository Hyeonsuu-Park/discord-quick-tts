package io.github.phs314.quicktts.bot.identity.application.port.in;

import io.github.phs314.quicktts.bot.identity.application.port.in.command.MarkDeviceUsedCommand;

/**
 * 기기를 지금 썼다고 적는다. 오래 안 쓴 PC 를 가려내려는 마지막 사용 시각이다 (ADR 0078, ADR 0082).
 * 기기 토큰 인증 필터가 인증한 뒤, 적을 때가 됐을 때만 부른다.
 */
public interface MarkDeviceUsedUseCase {

    /** 그 사이 해제된 기기거나 이미 한 시간 안에 적었으면 아무것도 하지 않는다. */
    void markUsed(MarkDeviceUsedCommand command);
}
