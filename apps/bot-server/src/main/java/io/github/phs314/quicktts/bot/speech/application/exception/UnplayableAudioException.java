package io.github.phs314.quicktts.bot.speech.application.exception;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.speech.domain.SpeechErrorCode;

public class UnplayableAudioException extends BusinessException {

    public UnplayableAudioException(String message) {
        super(SpeechErrorCode.UNPLAYABLE_AUDIO, message);
    }

    public UnplayableAudioException(String message, Throwable cause) {
        super(SpeechErrorCode.UNPLAYABLE_AUDIO, message, cause);
    }
}
