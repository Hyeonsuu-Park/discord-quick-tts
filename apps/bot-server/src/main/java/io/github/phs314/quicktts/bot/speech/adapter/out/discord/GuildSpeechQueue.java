package io.github.phs314.quicktts.bot.speech.adapter.out.discord;

import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.event.AudioEventAdapter;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import com.sedmelluq.discord.lavaplayer.track.AudioTrackEndReason;
import io.micrometer.core.instrument.Timer;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/**
 * 서버(길드) 하나의 음성 재생 순서. 앞 문장이 끝나야 다음 문장을 읽는다.
 *
 * <p>LavaPlayer 는 자기 잠금을 쥔 채로 {@link #onTrackEnd} 를 부르고, 이 큐는 자기 잠금을 쥔 채로 LavaPlayer 를 부른다.
 * {@link #onTrackEnd} 에서 이 큐의 잠금까지 잡으면 두 잠금을 반대 순서로 기다리다 둘 다 멈출 수 있으므로,
 * 다음 문장을 트는 일은 다른 스레드에 넘긴다.
 *
 * <p>문장이 순서에 들어와서 재생을 시작하기까지 기다린 시간을 {@code waitTimer} 로 잰다. 재생을 시작하지 못하고 버려진 문장은 세지 않는다.
 */
class GuildSpeechQueue extends AudioEventAdapter {

    private final AudioPlayer player;
    private final Timer waitTimer;
    private final Executor startNextExecutor;
    /** 이 큐의 잠금 안에서만 만진다. */
    private final Queue<AudioTrack> pending = new ArrayDeque<>();

    GuildSpeechQueue(AudioPlayer player, Timer waitTimer) {
        this(player, waitTimer, CompletableFuture::runAsync);
    }

    GuildSpeechQueue(AudioPlayer player, Timer waitTimer, Executor startNextExecutor) {
        this.player = player;
        this.waitTimer = waitTimer;
        this.startNextExecutor = startNextExecutor;
        player.addListener(this);
    }

    AudioPlayer player() {
        return player;
    }

    synchronized void enqueue(AudioTrack track) {
        track.setUserData(System.nanoTime());
        pending.offer(track);
        startNextIfIdle();
    }

    /** 지금 읽고 있는 문장은 빼고 센다. */
    synchronized int waitingCount() {
        return pending.size();
    }

    synchronized void clear() {
        pending.clear();
        player.stopTrack();
    }

    /** 그 뒤로는 이 큐를 쓰지 않는다. */
    synchronized void destroy() {
        pending.clear();
        player.destroy();
    }

    @Override
    public void onTrackStart(AudioPlayer player, AudioTrack track) {
        Long enqueuedAt = track.getUserData(Long.class);
        if (enqueuedAt != null) {
            waitTimer.record(System.nanoTime() - enqueuedAt, TimeUnit.NANOSECONDS);
        }
    }

    @Override
    public void onTrackEnd(AudioPlayer player, AudioTrack track, AudioTrackEndReason endReason) {
        if (endReason.mayStartNext) {
            startNextExecutor.execute(this::startNextIfIdle);
        }
    }

    private synchronized void startNextIfIdle() {
        AudioTrack next = pending.peek();
        if (next != null && player.startTrack(next, true)) {
            pending.poll();
        }
    }
}
