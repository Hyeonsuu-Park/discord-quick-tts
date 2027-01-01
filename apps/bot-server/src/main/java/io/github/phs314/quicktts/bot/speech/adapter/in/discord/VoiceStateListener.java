package io.github.phs314.quicktts.bot.speech.adapter.in.discord;

import io.github.phs314.quicktts.bot.speech.application.port.in.LeaveEmptyVoiceChannelUseCase;
import io.github.phs314.quicktts.bot.speech.application.port.in.SyncBotVoiceStateUseCase;
import io.github.phs314.quicktts.bot.speech.application.port.in.command.LeaveEmptyVoiceChannelCommand;
import io.github.phs314.quicktts.bot.speech.application.port.in.command.SyncBotVoiceStateCommand;
import io.github.phs314.quicktts.bot.speech.domain.vo.ChannelId;
import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceChannel;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.entities.channel.middleman.AudioChannel;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VoiceStateListener extends ListenerAdapter {

    private final LeaveEmptyVoiceChannelUseCase leaveEmptyVoiceChannelUseCase;
    private final SyncBotVoiceStateUseCase syncBotVoiceStateUseCase;

    @Override
    public void onGuildVoiceUpdate(GuildVoiceUpdateEvent event) {
        AudioChannel left = event.getChannelLeft();
        if (left == null) {
            return;
        }
        GuildId guildId = new GuildId(event.getGuild().getIdLong());
        if (event.getMember().getIdLong() == event.getJDA().getSelfUser().getIdLong()) {
            syncBotVoiceStateUseCase.sync(new SyncBotVoiceStateCommand(toVoiceChannel(guildId, left),
                    Optional.ofNullable(event.getChannelJoined()).map(joined -> toVoiceChannel(guildId, joined))));
        } else {
            leaveEmptyVoiceChannelUseCase.leaveIfEmpty(new LeaveEmptyVoiceChannelCommand(guildId));
        }
    }

    private static VoiceChannel toVoiceChannel(GuildId guildId, AudioChannel channel) {
        return new VoiceChannel(guildId, new ChannelId(channel.getIdLong()));
    }
}
