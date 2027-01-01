package io.github.phs314.quicktts.bot.settings.application.port.in;

import io.github.phs314.quicktts.bot.settings.application.port.in.command.ChangeVoiceCommand;
import io.github.phs314.quicktts.bot.settings.domain.vo.VoiceChoice;

public interface ChangeVoiceUseCase {

    /**
     * @throws io.github.phs314.quicktts.bot.settings.domain.UnknownVoiceException 없는 목소리일 때
     */
    VoiceChoice changeVoice(ChangeVoiceCommand command);
}
