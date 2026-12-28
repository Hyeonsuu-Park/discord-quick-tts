package io.github.phs314.quicktts.bot.guild.domain.vo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.phs314.quicktts.bot.guild.domain.GuildErrorCode;
import io.github.phs314.quicktts.bot.guild.domain.NotBotOwnerException;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import org.junit.jupiter.api.Test;

class BotOwnerTest {

    private static final DiscordUserId OWNER = new DiscordUserId(100L);
    private static final DiscordUserId SOMEONE = new DiscordUserId(200L);

    private final BotOwner botOwner = new BotOwner(OWNER);

    @Test
    void 봇_주인은_허용_목록을_다룰_수_있다() {
        assertThatCode(() -> botOwner.authorize(OWNER)).doesNotThrowAnyException();
    }

    @Test
    void 봇_주인이_아니면_NOT_BOT_OWNER_로_막는다() {
        assertThatThrownBy(() -> botOwner.authorize(SOMEONE))
                .isInstanceOfSatisfying(NotBotOwnerException.class,
                        e -> assertThat(e.code()).isEqualTo(GuildErrorCode.NOT_BOT_OWNER));
    }
}
