package io.github.phs314.quicktts.bot.identity.domain;

import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.ErrorKind;

/**
 * PC 를 디스코드 사용자에게 연결하지 못하는 까닭 (ADR 0084).
 */
public enum IdentityErrorCode implements ErrorCode {

    /** 없거나 만료된 연결 코드. */
    INVALID_PAIRING_CODE(ErrorKind.INVALID_ARGUMENT);

    private final ErrorKind kind;

    IdentityErrorCode(ErrorKind kind) {
        this.kind = kind;
    }

    @Override
    public ErrorKind kind() {
        return kind;
    }
}
