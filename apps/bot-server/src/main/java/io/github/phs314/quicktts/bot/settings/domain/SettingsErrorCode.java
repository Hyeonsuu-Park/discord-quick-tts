package io.github.phs314.quicktts.bot.settings.domain;

import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.ErrorKind;

/**
 * 사용자 설정을 보거나 바꾸지 못하는 까닭 (ADR 0084).
 */
public enum SettingsErrorCode implements ErrorCode {

    /** 고를 수 있는 목소리 목록에 없는 목소리. */
    UNKNOWN_VOICE(ErrorKind.INVALID_ARGUMENT),

    /** synthesis 서비스에서 고를 수 있는 목소리 목록을 받지 못함. */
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
