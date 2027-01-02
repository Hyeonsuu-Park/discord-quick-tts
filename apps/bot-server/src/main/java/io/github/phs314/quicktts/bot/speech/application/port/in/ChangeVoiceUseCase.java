package io.github.phs314.quicktts.bot.speech.application.port.in;

import io.github.phs314.quicktts.bot.speech.application.port.in.command.ChangeVoiceCommand;
import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceChoice;

public interface ChangeVoiceUseCase {

    /**
     * @throws io.github.phs314.quicktts.bot.speech.domain.UnknownVoiceException 없는 목소리일 때
     */
    VoiceChoice changeVoice(ChangeVoiceCommand command);
}
