package io.github.phs314.quicktts.synthesis.domain;

/**
 * 음성을 만들지 못하는 까닭. 부르는 쪽과 나누는 공개 오류 코드가 아니고, 공개 코드로 바꾸는 일은 웹 어댑터가 한다 (ADR 0084).
 */
public enum SynthesisErrorCode {

    /** 도메인 값이 규칙에 맞지 않음. */
    INVALID_VALUE(ErrorKind.INVALID_ARGUMENT),

    /** TTS 엔진이 음성을 만들지 못함. */
    SPEECH_SYNTHESIS_FAILED(ErrorKind.UNAVAILABLE);

    private final ErrorKind kind;

    SynthesisErrorCode(ErrorKind kind) {
        this.kind = kind;
    }

    public ErrorKind kind() {
        return kind;
    }
}
