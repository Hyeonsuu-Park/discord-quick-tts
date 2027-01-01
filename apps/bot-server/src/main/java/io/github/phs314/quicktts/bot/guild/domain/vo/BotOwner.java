package io.github.phs314.quicktts.bot.guild.domain.vo;

import io.github.phs314.quicktts.bot.guild.domain.NotBotOwnerException;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import java.util.Objects;

/**
 * Discord Developer Portal 에서 이 봇 앱을 만든 디스코드 사용자 (팀 소유면 팀 주인).
 */
public record BotOwner(DiscordUserId userId) {

    public BotOwner {
        Objects.requireNonNull(userId);
    }

    /**
     * @throws NotBotOwnerException 봇 주인이 아닐 때
     */
    public void authorize(DiscordUserId requester) {
        if (!userId.equals(requester)) {
            throw new NotBotOwnerException(requester);
        }
    }
}
