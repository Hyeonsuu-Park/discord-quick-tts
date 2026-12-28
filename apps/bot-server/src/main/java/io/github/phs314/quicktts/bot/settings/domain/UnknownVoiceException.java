package io.github.phs314.quicktts.bot.settings.domain;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.shared.domain.vo.VoiceId;

/**
 * 고를 수 있는 목소리 목록에 없는 목소리를 골랐을 때 던진다.
 */
public class UnknownVoiceException extends BusinessException {

    public UnknownVoiceException(VoiceId voiceId) {
        super(SettingsErrorCode.UNKNOWN_VOICE, "없는 목소리입니다: " + voiceId.value());
    }
}
