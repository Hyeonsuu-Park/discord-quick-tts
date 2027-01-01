package io.github.phs314.quicktts.bot.guild.application.port.in;

import io.github.phs314.quicktts.bot.guild.application.port.in.command.RemoveFromAllowlistCommand;

/**
 * 봇 주인이 아니면 {@link io.github.phs314.quicktts.bot.guild.domain.NotBotOwnerException} 을 던진다.
 */
public interface RemoveFromAllowlistUseCase {

    /**
     * 뺐으면 커밋된 뒤 {@link io.github.phs314.quicktts.bot.guild.domain.event.GuildRemovedFromAllowlist} 를
     * 받는 쪽이 봇을 내보내므로, 부르는 쪽은 나가기를 따로 부르지 않는다.
     *
     * @return 목록에서 뺐으면 true, 원래 없었으면 false
     */
    boolean remove(RemoveFromAllowlistCommand command);
}
