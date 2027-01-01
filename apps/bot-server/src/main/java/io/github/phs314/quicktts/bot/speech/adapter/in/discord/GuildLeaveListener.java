package io.github.phs314.quicktts.bot.speech.adapter.in.discord;

import io.github.phs314.quicktts.bot.speech.application.port.in.ClearBotVoiceStateUseCase;
import io.github.phs314.quicktts.bot.speech.application.port.in.command.ClearBotVoiceStateCommand;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.events.guild.GuildLeaveEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.springframework.stereotype.Component;

/**
 * 봇이 디스코드 서버에서 나갈 때 디스코드는 봇의 음성 채널 소식을 따로 보내지 않아서
 * {@link VoiceStateListener} 로는 알 수 없다.
 */
@Component
@RequiredArgsConstructor
public class GuildLeaveListener extends ListenerAdapter {

    private final ClearBotVoiceStateUseCase clearBotVoiceStateUseCase;

    @Override
    public void onGuildLeave(GuildLeaveEvent event) {
        clearBotVoiceStateUseCase.clear(new ClearBotVoiceStateCommand(new GuildId(event.getGuild().getIdLong())));
    }
}
