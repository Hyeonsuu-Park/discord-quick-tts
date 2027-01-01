package io.github.phs314.quicktts.bot.speech.application.port.out;

import io.github.phs314.quicktts.bot.speech.domain.vo.Audio;
import io.github.phs314.quicktts.bot.speech.domain.vo.SpokenText;
import io.github.phs314.quicktts.bot.shared.domain.vo.VoiceId;

public interface TextToSpeechPort {

    /**
     * 음성을 만들지 못하면 {@code BusinessException}(종류 {@code UNAVAILABLE}) 이 그대로 올라간다.
     */
    Audio synthesize(SpokenText text, VoiceId voiceId);
}
