package io.github.phs314.quicktts.bot.speech.adapter.out.synthesis;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.speech.domain.SpeechErrorCode;

public class SynthesisServiceUnavailableException extends BusinessException {

    public SynthesisServiceUnavailableException(String message, Throwable cause) {
        super(SpeechErrorCode.SPEECH_SYNTHESIS_FAILED, message, cause);
    }
}
