package io.github.phs314.quicktts.bot.shared.domain;

/**
 * 모든 컨텍스트가 함께 쓰는 오류 코드 (ADR 0084).
 */
public enum SharedErrorCode implements ErrorCode {

    /** 도메인 값이 규칙에 맞지 않음. */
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
