package io.github.phs314.quicktts.bot.speech.adapter.out.discord;

import com.sedmelluq.discord.lavaplayer.container.MediaContainerDetection;
import com.sedmelluq.discord.lavaplayer.container.MediaContainerDetectionResult;
import com.sedmelluq.discord.lavaplayer.container.MediaContainerHints;
import com.sedmelluq.discord.lavaplayer.container.MediaContainerRegistry;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import com.sedmelluq.discord.lavaplayer.track.AudioReference;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import io.github.phs314.quicktts.bot.speech.application.exception.BotCannotJoinVoiceChannelException;
import io.github.phs314.quicktts.bot.speech.application.exception.UnplayableAudioException;
import io.github.phs314.quicktts.bot.speech.application.port.out.SpeechPlayerPort;
import io.github.phs314.quicktts.bot.speech.domain.vo.Audio;
import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceChannel;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.annotation.PreDestroy;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.middleman.AudioChannel;
import net.dv8tion.jda.api.exceptions.InsufficientPermissionException;
import net.dv8tion.jda.api.managers.AudioManager;
import net.dv8tion.jda.api.sharding.ShardManager;
import org.springframework.stereotype.Component;

@Component
public class SpeechPlayerDiscordAdapter implements SpeechPlayerPort {

    static final String QUEUE_WAIT_METRIC = "quicktts.speech.queue.wait";

    /** 형식을 알아낼 때 LavaPlayer 가 로그와 트랙 정보에 쓰는 이름. 메모리의 음성이라 주소는 없다. */
    private static final AudioReference SPEECH = new AudioReference("quicktts-speech", "Quick TTS");

    private final ShardManager shardManager;
    private final AudioPlayerManager playerManager = new DefaultAudioPlayerManager();
    private final Map<GuildId, GuildSpeechQueue> queues = new ConcurrentHashMap<>();
    private final Timer queueWaitTimer;

    public SpeechPlayerDiscordAdapter(ShardManager shardManager, MeterRegistry meterRegistry) {
        this.shardManager = shardManager;
        this.queueWaitTimer = meterRegistry.timer(QUEUE_WAIT_METRIC);
    }

    @PreDestroy
    void shutdown() {
        playerManager.shutdown();
    }

    @Override
    public void speak(VoiceChannel channel, Audio audio) {
        // 재생할 수 없는 음성이면 채널에 들어가기 전에 실패한다.
        AudioTrack track = toTrack(audio);
        join(channel);
        queueOf(channel.guildId()).enqueue(track);
    }

    @Override
    public int waitingCount(GuildId guildId) {
        GuildSpeechQueue queue = queues.get(guildId);
        return queue == null ? 0 : queue.waitingCount();
    }

    /**
     * @throws BotCannotJoinVoiceChannelException 채널을 찾지 못했거나(방금 지워졌거나 디스코드에 다시 붙는 중) 들어갈 권한이 없을 때.
     *                                            조용히 넘어가면 앱은 성공을 보는데 소리가 나지 않는다
     */
    private void join(VoiceChannel channel) {
        Guild guild = shardManager.getGuildById(channel.guildId().value());
        AudioChannel audioChannel = guild == null ? null : guild.getChannelById(AudioChannel.class, channel.channelId().value());
        if (audioChannel == null) {
            throw new BotCannotJoinVoiceChannelException(channel,
                    new IllegalStateException(guild == null ? "디스코드 서버를 찾을 수 없습니다." : "음성 채널을 찾을 수 없습니다."));
        }
        AudioManager audioManager = guild.getAudioManager();
        if (audioManager.getSendingHandler() == null) {
            audioManager.setSendingHandler(new AudioPlayerSendHandler(queueOf(channel.guildId()).player()));
        }
        if (!audioChannel.equals(audioManager.getConnectedChannel())) {
            try {
                audioManager.openAudioConnection(audioChannel);
            } catch (InsufficientPermissionException e) {
                throw new BotCannotJoinVoiceChannelException(channel, e);
            }
        }
    }

    @Override
    public void leave(GuildId guildId) {
        GuildSpeechQueue queue = queues.get(guildId);
        if (queue != null) {
            queue.clear();
        }
        Guild guild = shardManager.getGuildById(guildId.value());
        // 아직 들어가는 중이라 isConnected() 가 false 여도 닫아야 들어가기가 취소된다. 연결이 없으면 아무 일도 없다.
        if (guild != null) {
            guild.getAudioManager().closeAudioConnection();
        }
    }

    /**
     * 디스코드는 봇이 나간 디스코드 서버의 음성 연결을 닫고 {@link AudioManager} 도 버린다. 다시 초대되면 새 AudioManager 에
     * 새 플레이어를 붙이므로, 옛 플레이어와 남은 문장은 여기서 버린다. 남겨 두면 다시 들어갔을 때 옛 문장이 읽힌다.
     */
    @Override
    public void forget(GuildId guildId) {
        GuildSpeechQueue queue = queues.remove(guildId);
        if (queue != null) {
            queue.destroy();
        }
    }

    private GuildSpeechQueue queueOf(GuildId guildId) {
        return queues.computeIfAbsent(guildId, id -> new GuildSpeechQueue(playerManager.createPlayer(), queueWaitTimer));
    }

    /**
     * 형식을 알아낼 때 스트림을 앞에서부터 읽으므로 재생에는 새 스트림을 준다.
     */
    static AudioTrack toTrack(Audio audio) {
        MediaContainerDetectionResult result;
        try {
            result = new MediaContainerDetection(MediaContainerRegistry.DEFAULT_REGISTRY, SPEECH,
                    new ByteArraySeekableInputStream(audio.content()),
                    MediaContainerHints.from(null, audio.format())).detectContainer();
        } catch (FriendlyException e) {
            throw new UnplayableAudioException("음성 형식을 알아내지 못했습니다.", e);
        }
        if (!result.isContainerDetected() || result.isReference() || !result.isSupportedFile()) {
            throw new UnplayableAudioException("재생할 수 없는 음성 형식입니다: " + audio.format());
        }
        return result.getContainerDescriptor()
                .createTrack(result.getTrackInfo(), new ByteArraySeekableInputStream(audio.content()));
    }
}
