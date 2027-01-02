package io.github.phs314.quicktts.bot.speech.domain;

import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.ErrorKind;

public enum SpeechErrorCode implements ErrorCode {

    AUTHOR_NOT_IN_VOICE_CHANNEL(ErrorKind.FAILED_PRECONDITION),

    VOICE_CHANNEL_IN_USE(ErrorKind.FAILED_PRECONDITION),

    BOT_CANNOT_JOIN_VOICE_CHANNEL(ErrorKind.PERMISSION_DENIED),

    SPEECH_QUEUE_FULL(ErrorKind.RESOURCE_EXHAUSTED),

    UNKNOWN_VOICE(ErrorKind.INVALID_ARGUMENT),

    VOICE_CHOICES_UNAVAILABLE(ErrorKind.UNAVAILABLE),

    SPEECH_SYNTHESIS_FAILED(ErrorKind.UNAVAILABLE),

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
