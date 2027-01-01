package io.github.phs314.quicktts.bot.speech.application.exception;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.speech.domain.SpeechErrorCode;
import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceChannel;

/**
 * 채널 인원이 꽉 찼거나, 봇에게 연결 권한이 없거나, 봇이 채널을 찾지 못할 때(방금 지워졌거나 디스코드에 다시 붙는 중) 던진다.
 */
public class BotCannotJoinVoiceChannelException extends BusinessException {

    public BotCannotJoinVoiceChannelException(VoiceChannel channel, Throwable cause) {
        super(SpeechErrorCode.BOT_CANNOT_JOIN_VOICE_CHANNEL, "봇이 이 음성 채널에 들어갈 수 없습니다. 채널 인원이 꽉 찼거나 봇에게 연결 권한이 없습니다: " + channel, cause);
    }
}
