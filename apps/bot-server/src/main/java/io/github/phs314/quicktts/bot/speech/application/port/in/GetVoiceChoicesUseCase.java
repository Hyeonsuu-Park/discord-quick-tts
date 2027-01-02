package io.github.phs314.quicktts.bot.speech.application.port.in;

import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceChoices;

public interface GetVoiceChoicesUseCase {

    VoiceChoices getVoiceChoices();
}
