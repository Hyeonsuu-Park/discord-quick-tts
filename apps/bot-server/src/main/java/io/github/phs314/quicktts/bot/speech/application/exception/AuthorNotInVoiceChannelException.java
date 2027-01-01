package io.github.phs314.quicktts.bot.speech.application.exception;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import io.github.phs314.quicktts.bot.speech.domain.SpeechErrorCode;

public class AuthorNotInVoiceChannelException extends BusinessException {

    public AuthorNotInVoiceChannelException(DiscordUserId author) {
        super(SpeechErrorCode.AUTHOR_NOT_IN_VOICE_CHANNEL, "사용자 " + author.value() + " 가 음성 채널에 없습니다.");
    }
}
