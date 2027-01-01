package io.github.phs314.quicktts.bot.guild.domain;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;

public class NotBotOwnerException extends BusinessException {

    public NotBotOwnerException(DiscordUserId requester) {
        super(GuildErrorCode.NOT_BOT_OWNER, "봇 주인만 허용 목록을 다룰 수 있습니다: " + requester.value());
    }
}
