package io.github.phs314.quicktts.bot.speech.adapter.out.synthesis;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.speech.domain.SpeechErrorCode;

/**
 * synthesis 서비스에 닿지 못했거나 서비스가 실패를 돌려줬을 때 던진다.
 */
public class SynthesisServiceUnavailableException extends BusinessException {

    public SynthesisServiceUnavailableException(String message, Throwable cause) {
        super(SpeechErrorCode.SPEECH_SYNTHESIS_FAILED, message, cause);
    }
}
