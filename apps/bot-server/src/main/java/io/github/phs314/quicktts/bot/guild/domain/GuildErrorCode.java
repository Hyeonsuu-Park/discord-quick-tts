package io.github.phs314.quicktts.bot.guild.domain;

import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.ErrorKind;

/**
 * 허용 목록을 다루지 못하는 까닭 (ADR 0084).
 */
public enum GuildErrorCode implements ErrorCode {

    /** 봇 주인이 아님. */
    NOT_BOT_OWNER(ErrorKind.PERMISSION_DENIED);

    private final ErrorKind kind;

    GuildErrorCode(ErrorKind kind) {
        this.kind = kind;
    }

    @Override
    public ErrorKind kind() {
        return kind;
    }
}
