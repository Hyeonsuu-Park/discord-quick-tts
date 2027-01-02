package io.github.phs314.quicktts.bot.speech.domain;

import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceChannel;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * 봇이 들어가 있거나 들어가는 중인 음성 채널 (디스코드 API 의 Voice State).
 * 봇 서버가 들어가기로 정한 순간 채널을 적으므로, 디스코드 음성 연결이 끝나기 전에 온 다른 채널의 문장도 막는다.
 */
public class BotVoiceState {

    /**
     * 기다리는 문장은 여기까지만 받는다. 한 문장이 길어야 몇 초라서,
     * 그보다 많이 쌓이면 사람이 대화에 쓰는 속도가 아니고 뒤 문장은 몇 분 뒤에야 읽힌다.
     */
    public static final int MAX_WAITING = 20;

    private final GuildId guildId;
    private VoiceChannel channel;

    private BotVoiceState(GuildId guildId) {
        this.guildId = Objects.requireNonNull(guildId);
    }

    public static BotVoiceState empty(GuildId guildId) {
        return new BotVoiceState(guildId);
    }

    /**
     * 이 채널에서 문장을 읽어도 되는지 정한다. 먼저 온 채널 우선이라, 봇이 있는 채널에 사람이 남아 있으면 다른 채널로 갈 수 없다.
     *
     * @param hasHumanMembers 음성 채널에 봇 말고 사람이 한 명이라도 있는지
     * @param waiting         이 디스코드 서버에서 읽을 차례를 기다리는 문장 수. 지금 읽고 있는 문장은 빼고 센다
     */
    public SpeakDecision decideToSpeakIn(VoiceChannel requested, Predicate<VoiceChannel> hasHumanMembers, int waiting) {
        requireSameGuild(requested);
        if (channel != null && !channel.equals(requested) && hasHumanMembers.test(channel)) {
            return SpeakDecision.CHANNEL_IN_USE;
        }
        return waiting >= MAX_WAITING ? SpeakDecision.QUEUE_FULL : SpeakDecision.ALLOWED;
    }

    /** 봇이 들어간 채널을 적는다. 들어가도 되는지는 그 전에 {@link #decideToSpeakIn} 으로 정한다. */
    public void join(VoiceChannel joined) {
        requireSameGuild(joined);
        channel = joined;
    }

    /**
     * @return 나갔으면 true. 봇을 음성 채널에서 내보내야 한다
     */
    public boolean leaveIfEmpty(Predicate<VoiceChannel> hasHumanMembers) {
        if (channel == null || hasHumanMembers.test(channel)) {
            return false;
        }
        channel = null;
        return true;
    }

    /**
     * 봇이 디스코드 서버에서 나가서 음성 채널에 더는 있을 수 없을 때 쓴다. 채널에 사람이 있어도 지운다.
     */
    public void clear() {
        channel = null;
    }

    /**
     * 디스코드에서 봇이 다른 채널로 옮겨지거나 끊긴 것(디스코드의 Voice State Update)을 반영한다. 지금 채널이 {@code from} 일 때만 바꾸고,
     * 이미 다른 채널이면 봇 서버가 옮겨 가는 중이라 그대로 둔다.
     *
     * @param to 봇이 옮겨진 채널. 끊겼으면 빈 값
     * @return 채널이 없어졌으면 true. 남은 문장을 버려야 한다
     */
    public boolean applyUpdate(VoiceChannel from, Optional<VoiceChannel> to) {
        requireSameGuild(from);
        to.ifPresent(this::requireSameGuild);
        if (!from.equals(channel)) {
            return false;
        }
        channel = to.orElse(null);
        return channel == null;
    }

    public GuildId guildId() {
        return guildId;
    }

    public Optional<VoiceChannel> channel() {
        return Optional.ofNullable(channel);
    }

    private void requireSameGuild(VoiceChannel other) {
        if (!other.guildId().equals(guildId)) {
            throw new IllegalArgumentException("다른 디스코드 서버의 음성 채널입니다: " + other);
        }
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof BotVoiceState other && guildId.equals(other.guildId);
    }

    @Override
    public int hashCode() {
        return guildId.hashCode();
    }

    @Override
    public String toString() {
        return "BotVoiceState[guildId=" + guildId + ", channel=" + channel + "]";
    }
}
