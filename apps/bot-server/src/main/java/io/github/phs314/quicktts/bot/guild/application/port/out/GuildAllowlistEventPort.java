package io.github.phs314.quicktts.bot.guild.application.port.out;

import io.github.phs314.quicktts.bot.guild.domain.event.GuildRemovedFromAllowlist;

/** 받는 쪽은 트랜잭션이 커밋된 뒤에 받는다. */
public interface GuildAllowlistEventPort {

    void publish(GuildRemovedFromAllowlist event);
}
