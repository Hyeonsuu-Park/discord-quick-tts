package io.github.phs314.quicktts.bot.speech.application.exception;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.speech.domain.SpeechErrorCode;

/**
 * 사용자의 문장을 읽을 목소리를 알아내지 못했을 때 던진다. 다른 컨텍스트의 실패를 speech 의 말로 바꾼 것이다.
 */
public class UserVoiceUnavailableException extends BusinessException {

    public UserVoiceUnavailableException(Throwable cause) {
        super(SpeechErrorCode.USER_VOICE_UNAVAILABLE, "읽을 목소리를 알아내지 못했습니다.", cause);
    }
}
