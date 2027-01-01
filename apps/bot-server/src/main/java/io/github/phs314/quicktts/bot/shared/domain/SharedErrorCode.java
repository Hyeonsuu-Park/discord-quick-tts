package io.github.phs314.quicktts.bot.shared.domain;

public enum SharedErrorCode implements ErrorCode {

    INVALID_VALUE(ErrorKind.INVALID_ARGUMENT);

    private final ErrorKind kind;

    SharedErrorCode(ErrorKind kind) {
        this.kind = kind;
    }

    @Override
    public ErrorKind kind() {
        return kind;
    }
}
