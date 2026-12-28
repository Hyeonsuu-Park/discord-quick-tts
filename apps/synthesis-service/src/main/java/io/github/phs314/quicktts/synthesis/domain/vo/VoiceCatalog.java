package io.github.phs314.quicktts.synthesis.domain.vo;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 엔진들이 지금 낼 수 있는 목소리와, 그 가운데 무엇을 기본으로 쓰고 무엇으로 대신 읽을지 (ADR 0085).
 *
 * @param voices          낼 수 있는 목소리
 * @param defaultVoiceId  목소리를 고르지 않았을 때 쓰는 목소리. {@code voices} 안에 있다.
 * @param fallbackVoiceId 다른 목소리로 읽지 못했을 때 대신 읽을 목소리. {@code voices} 안에 없으면 대신 읽지 않는다.
 */
public record VoiceCatalog(List<Voice> voices, VoiceId defaultVoiceId, VoiceId fallbackVoiceId) {

    public VoiceCatalog {
        voices = List.copyOf(voices);
        Objects.requireNonNull(fallbackVoiceId);
        if (!offers(voices, defaultVoiceId)) {
            throw new IllegalStateException("기본 목소리가 목소리 목록에 없습니다.");
        }
    }

    /**
     * 바라는 기본 목소리로 목록을 만든다. 그 목소리를 낼 수 없으면 첫 목소리가 기본이 된다.
     *
     * @throws IllegalStateException 낼 수 있는 목소리가 하나도 없을 때
     */
    public static VoiceCatalog of(List<Voice> voices, VoiceId preferredDefault, VoiceId fallbackVoiceId) {
        if (voices.isEmpty()) {
            throw new IllegalStateException("낼 수 있는 목소리가 하나도 없습니다.");
        }
        VoiceId defaultVoiceId = offers(voices, preferredDefault) ? preferredDefault : voices.getFirst().id();
        return new VoiceCatalog(voices, defaultVoiceId, fallbackVoiceId);
    }

    /** 이 목소리로 읽지 못했을 때 대신 읽을 목소리. 대신 읽을 목소리마저 못 읽었거나 낼 수 없으면 빈 값. */
    public Optional<VoiceId> fallbackFor(VoiceId failed) {
        return failed.equals(fallbackVoiceId) || !offers(voices, fallbackVoiceId)
                ? Optional.empty()
                : Optional.of(fallbackVoiceId);
    }

    private static boolean offers(List<Voice> voices, VoiceId voiceId) {
        return voices.stream().anyMatch(voice -> voice.id().equals(voiceId));
    }
}
