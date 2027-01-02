package io.github.phs314.quicktts.bot.speech.adapter.out.synthesis;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.speech.domain.SpeechErrorCode;

public class SynthesisServiceUnavailableException extends BusinessException {

    public SynthesisServiceUnavailableException(SpeechErrorCode code, String message, Throwable cause) {
        super(code, message, cause);
    }
}
