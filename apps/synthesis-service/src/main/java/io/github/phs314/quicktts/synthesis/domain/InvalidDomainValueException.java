package io.github.phs314.quicktts.synthesis.domain;


/**
 * 도메인 값이 규칙에 맞지 않을 때 던진다.
 */
public class InvalidDomainValueException extends BusinessException {

    public InvalidDomainValueException(String message) {
        super(SynthesisErrorCode.INVALID_VALUE, message);
    }

    public InvalidDomainValueException(String message, Throwable cause) {
        super(SynthesisErrorCode.INVALID_VALUE, message, cause);
    }
}
