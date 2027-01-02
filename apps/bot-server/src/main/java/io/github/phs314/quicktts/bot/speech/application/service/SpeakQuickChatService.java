package io.github.phs314.quicktts.bot.speech.application.service;

import io.github.phs314.quicktts.bot.speech.application.exception.AuthorNotInVoiceChannelException;
import io.github.phs314.quicktts.bot.speech.application.exception.SpeechQueueFullException;
import io.github.phs314.quicktts.bot.speech.application.exception.VoiceChannelInUseException;
import io.github.phs314.quicktts.bot.speech.application.port.in.SpeakQuickChatUseCase;
import io.github.phs314.quicktts.bot.speech.application.port.in.command.SpeakQuickChatCommand;
import io.github.phs314.quicktts.bot.speech.application.port.in.dto.VoiceChannelDto;
import io.github.phs314.quicktts.bot.speech.application.port.out.BotVoiceStatePort;
import io.github.phs314.quicktts.bot.speech.application.port.out.SpeechPlayerPort;
import io.github.phs314.quicktts.bot.speech.application.port.out.TextToSpeechPort;
import io.github.phs314.quicktts.bot.speech.application.port.out.UserSettingsPort;
import io.github.phs314.quicktts.bot.speech.application.port.out.VoiceChoicesPort;
import io.github.phs314.quicktts.bot.speech.application.port.out.VoiceStatePort;
import io.github.phs314.quicktts.bot.speech.domain.BotVoiceState;
import io.github.phs314.quicktts.bot.speech.domain.UserSettings;
import io.github.phs314.quicktts.bot.speech.domain.normalization.TextNormalizer;
import io.github.phs314.quicktts.bot.speech.domain.vo.Audio;
import io.github.phs314.quicktts.bot.speech.domain.vo.SpokenText;
import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceChannel;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceId;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SpeakQuickChatService implements SpeakQuickChatUseCase {

    private final VoiceStatePort voiceStatePort;
    private final TextToSpeechPort textToSpeechPort;
    private final SpeechPlayerPort speechPlayerPort;
    private final BotVoiceStatePort botVoiceStatePort;
    private final UserSettingsPort userSettingsPort;
    private final VoiceChoicesPort voiceChoicesPort;

    @Override
    public void speak(SpeakQuickChatCommand command) {
        SpokenText text = TextNormalizer.normalize(command.message());
        GuildId guildId = currentChannelOf(command.author()).guildId();

        Audio audio = textToSpeechPort.synthesize(text, voiceOf(command.author()));

        // 같은 디스코드 서버에서는 채널 정하기와 재생 순서 넣기가 한 번에 하나씩 일어나서 다른 채널의 요청이 끼어들지 못한다.
        botVoiceStatePort.withLockedState(guildId, state -> {
            VoiceChannel channel = channelAfterSynthesis(command.author(), guildId);
            switch (state.decideToSpeakIn(channel, voiceStatePort::hasHumanMembers, speechPlayerPort.waitingCount(guildId))) {
                case CHANNEL_IN_USE -> throw inUseException(state);
                case QUEUE_FULL -> throw new SpeechQueueFullException(BotVoiceState.MAX_WAITING);
                case ALLOWED -> {
                    // 읽지 못하면(권한 없음, 재생할 수 없는 음성 등) 예외가 나서 상태는 그대로 남는다.
                    speechPlayerPort.speak(channel, audio);
                    state.join(channel);
                }
            }
        });
    }

    private VoiceId voiceOf(DiscordUserId author) {
        Optional<VoiceId> chosen = userSettingsPort.find(author).flatMap(UserSettings::voiceId);
        return voiceChoicesPort.getVoiceChoices().chosenOrDefault(chosen).id();
    }

    /**
     * 음성을 만드는 몇 초 사이에 보낸 사람이 나가거나 옮겼을 수 있어서 다시 본다. 다른 디스코드 서버로 옮겼으면
     * 엉뚱한 사람들에게 읽어 주지 않도록 채널에 없는 것으로 다룬다.
     * 잠금 안에서 불러야 한다. 밖에서 보면 그 직후에 나갔다는 소식이 먼저 처리되어 봇이 빈 채널에 들어간다.
     */
    private VoiceChannel channelAfterSynthesis(DiscordUserId author, GuildId guildId) {
        VoiceChannel channel = currentChannelOf(author);
        if (!channel.guildId().equals(guildId)) {
            throw new AuthorNotInVoiceChannelException(author);
        }
        return channel;
    }

    private VoiceChannel currentChannelOf(DiscordUserId author) {
        return voiceStatePort.findUserVoiceChannel(author)
                .map(VoiceChannelDto::channel)
                .orElseThrow(() -> new AuthorNotInVoiceChannelException(author));
    }

    private VoiceChannelInUseException inUseException(BotVoiceState state) {
        VoiceChannel inUse = state.channel().orElseThrow();
        return new VoiceChannelInUseException(voiceStatePort.findChannelDetails(inUse)
                .orElseGet(() -> new VoiceChannelDto(inUse, "", null, "알 수 없음")));
    }
}
