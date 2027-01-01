package io.github.phs314.quicktts.bot.guild.domain;

import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.ErrorKind;

public enum GuildErrorCode implements ErrorCode {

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
