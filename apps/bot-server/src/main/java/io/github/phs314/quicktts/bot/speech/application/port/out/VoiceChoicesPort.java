package io.github.phs314.quicktts.bot.speech.application.port.out;

import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceChoices;

public interface VoiceChoicesPort {

    VoiceChoices getVoiceChoices();
}
