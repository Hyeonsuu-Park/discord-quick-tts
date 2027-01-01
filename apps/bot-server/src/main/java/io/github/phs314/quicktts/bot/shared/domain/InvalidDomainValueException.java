package io.github.phs314.quicktts.bot.shared.domain;

public class InvalidDomainValueException extends BusinessException {

    public InvalidDomainValueException(String message) {
        super(SharedErrorCode.INVALID_VALUE, message);
    }

    public InvalidDomainValueException(String message, Throwable cause) {
        super(SharedErrorCode.INVALID_VALUE, message, cause);
    }
}
