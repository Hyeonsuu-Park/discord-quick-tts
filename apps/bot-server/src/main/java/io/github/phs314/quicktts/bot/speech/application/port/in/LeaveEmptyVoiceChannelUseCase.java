package io.github.phs314.quicktts.bot.speech.application.port.in;

import io.github.phs314.quicktts.bot.speech.application.port.in.command.LeaveEmptyVoiceChannelCommand;

public interface LeaveEmptyVoiceChannelUseCase {

    void leaveIfEmpty(LeaveEmptyVoiceChannelCommand command);
}
