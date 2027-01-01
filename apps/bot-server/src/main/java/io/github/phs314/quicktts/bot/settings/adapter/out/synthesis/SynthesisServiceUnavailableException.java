package io.github.phs314.quicktts.bot.settings.adapter.out.synthesis;

import io.github.phs314.quicktts.bot.settings.domain.SettingsErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.BusinessException;

public class SynthesisServiceUnavailableException extends BusinessException {

    public SynthesisServiceUnavailableException(String message, Throwable cause) {
        super(SettingsErrorCode.VOICE_CHOICES_UNAVAILABLE, message, cause);
    }
}
