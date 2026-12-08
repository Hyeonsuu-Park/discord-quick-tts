package io.github.phs314.quicktts.bot.guild.domain.vo;

import io.github.phs314.quicktts.bot.guild.domain.NotBotOwnerException;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import java.util.Objects;

/**
 * 봇 주인. Discord Developer Portal 에서 이 봇 앱을 만든 디스코드 사용자(팀 소유면 팀 주인)이고,
 * 허용 목록을 보거나 바꿀 수 있는 유일한 사람이다.
 *
 * @param userId 봇 주인인 디스코드 사용자
 */
public record BotOwner(DiscordUserId userId) {

    public BotOwner {
        Objects.requireNonNull(userId);
    }

    /**
     * 허용 목록을 다루려는 사람이 봇 주인인지 확인한다.
     *
     * @throws NotBotOwnerException 봇 주인이 아닐 때
     */
    public void authorize(DiscordUserId requester) {
        if (!userId.equals(requester)) {
            throw new NotBotOwnerException(requester);
        }
    }
}
