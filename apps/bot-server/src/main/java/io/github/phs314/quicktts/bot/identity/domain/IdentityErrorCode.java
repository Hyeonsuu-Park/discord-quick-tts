package io.github.phs314.quicktts.bot.identity.domain;

import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.ErrorKind;

public enum IdentityErrorCode implements ErrorCode {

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
