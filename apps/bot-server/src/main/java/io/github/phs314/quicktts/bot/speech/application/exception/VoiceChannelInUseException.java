package io.github.phs314.quicktts.bot.speech.application.exception;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.speech.application.port.in.dto.VoiceChannelDto;
import io.github.phs314.quicktts.bot.speech.domain.SpeechErrorCode;

public class VoiceChannelInUseException extends BusinessException {

    public VoiceChannelInUseException(VoiceChannelDto inUse) {
        super(SpeechErrorCode.VOICE_CHANNEL_IN_USE,
                "봇이 이 디스코드 서버의 다른 음성 채널(" + inUse.channelName() + ")에서 쓰이고 있습니다.");
    }
}
