package io.github.phs314.quicktts.bot.settings.domain.vo;

import io.github.phs314.quicktts.bot.settings.domain.UnknownVoiceException;
import io.github.phs314.quicktts.bot.shared.domain.vo.VoiceId;
import java.util.List;
import java.util.Optional;

/**
 * @param defaultVoiceId {@code choices} 안에 있다
 */
public record VoiceChoices(List<VoiceChoice> choices, VoiceId defaultVoiceId) {

    public VoiceChoices {
        choices = List.copyOf(choices);
        if (choices.stream().noneMatch(choice -> choice.id().equals(defaultVoiceId))) {
            throw new IllegalStateException("기본 목소리가 목소리 목록에 없습니다.");
        }
    }

    public Optional<VoiceChoice> find(VoiceId id) {
        return choices.stream().filter(choice -> choice.id().equals(id)).findFirst();
    }

    /**
     * @throws UnknownVoiceException 목록에 없는 목소리일 때
     */
    public VoiceChoice choose(VoiceId id) {
        return find(id).orElseThrow(() -> new UnknownVoiceException(id));
    }

    /** 고른 적이 없거나 목록에 없는 목소리면 기본 목소리. */
    public VoiceChoice chosenOrDefault(Optional<VoiceId> chosen) {
        return chosen.flatMap(this::find).orElseGet(() -> find(defaultVoiceId).orElseThrow());
    }
}
