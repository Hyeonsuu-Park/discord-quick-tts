package io.github.phs314.quicktts.bot.shared.adapter.in.discord;

import net.dv8tion.jda.api.hooks.EventListener;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;

/**
 * 구현체를 스프링 빈으로 만들면 명령 등록과 이벤트 구독이 한 번에 된다.
 */
public interface DiscordSlashCommand extends EventListener {

    SlashCommandData definition();
}
