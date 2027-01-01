package io.github.phs314.quicktts.bot.settings.domain;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.shared.domain.vo.VoiceId;

public class UnknownVoiceException extends BusinessException {

    public UnknownVoiceException(VoiceId voiceId) {
        super(SettingsErrorCode.UNKNOWN_VOICE, "없는 목소리입니다: " + voiceId.value());
    }
}
