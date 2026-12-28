package io.github.phs314.quicktts.synthesis.domain;

import java.util.Objects;

/**
 * 사용자에게 알려 줄 수 있는, 예상한 실패. 도메인 규칙 위반, 유스케이스 흐름의 실패, 출력 포트가 약속한 바깥 실패가
 * 모두 이것을 상속한다. 코드가 잘못돼 생기는 실패(불변식이 깨짐)는 상속하지 않고 JDK 예외를 쓴다 (ADR 0025).
 */
public abstract class BusinessException extends RuntimeException {

    private final SynthesisErrorCode code;

    protected BusinessException(SynthesisErrorCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = Objects.requireNonNull(code);
    }

    protected BusinessException(SynthesisErrorCode code, String message) {
        this(code, message, null);
    }

    public ErrorKind kind() {
        return code.kind();
    }

    /** 도메인의 오류 코드. 클라이언트에 보낼 공개 오류 코드는 웹 어댑터가 이것으로 고른다 (ADR 0084). */
    public SynthesisErrorCode code() {
        return code;
    }
}
