package io.github.phs314.quicktts.bot.speech.application.port.in;

import io.github.phs314.quicktts.bot.speech.application.port.in.command.ClearBotVoiceStateCommand;

public interface ClearBotVoiceStateUseCase {

    void clear(ClearBotVoiceStateCommand command);
}
