package io.github.phs314.quicktts.bot.settings.domain;

import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.ErrorKind;

public enum SettingsErrorCode implements ErrorCode {

    UNKNOWN_VOICE(ErrorKind.INVALID_ARGUMENT),

    VOICE_CHOICES_UNAVAILABLE(ErrorKind.UNAVAILABLE);

    private final ErrorKind kind;

    SettingsErrorCode(ErrorKind kind) {
        this.kind = kind;
    }

    @Override
    public ErrorKind kind() {
        return kind;
    }
}
