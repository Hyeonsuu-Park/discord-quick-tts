package io.github.phs314.quicktts.bot.speech.domain;

import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.ErrorKind;

/**
 * 문장을 읽어 주지 못하는 까닭 (ADR 0084).
 */
public enum SpeechErrorCode implements ErrorCode {

    /** 문장을 보낸 사람이 봇이 있는 디스코드 서버의 음성 채널에 없음. */
    AUTHOR_NOT_IN_VOICE_CHANNEL(ErrorKind.FAILED_PRECONDITION),

    /** 봇이 같은 디스코드 서버의 다른 음성 채널에서 쓰이고 있음. */
    VOICE_CHANNEL_IN_USE(ErrorKind.FAILED_PRECONDITION),

    /** 봇이 그 음성 채널에 들어갈 수 없음. */
    BOT_CANNOT_JOIN_VOICE_CHANNEL(ErrorKind.PERMISSION_DENIED),

    /** 그 디스코드 서버의 읽을 차례가 꽉 참. */
    SPEECH_QUEUE_FULL(ErrorKind.RESOURCE_EXHAUSTED),

    /** 읽을 목소리를 알아내지 못함. */
    USER_VOICE_UNAVAILABLE(ErrorKind.UNAVAILABLE),

    /** synthesis 서비스에서 음성을 받지 못함. */
    SPEECH_SYNTHESIS_FAILED(ErrorKind.UNAVAILABLE),

    /** 받은 음성을 음성 채널에 틀 수 없음. */
    UNPLAYABLE_AUDIO(ErrorKind.UNAVAILABLE);

    private final ErrorKind kind;

    SpeechErrorCode(ErrorKind kind) {
        this.kind = kind;
    }

    @Override
    public ErrorKind kind() {
        return kind;
    }
}
