package io.github.phs314.quicktts.bot.speech.application.port.in;

import io.github.phs314.quicktts.bot.speech.application.port.in.command.SyncBotVoiceStateCommand;

/**
 * 관리자가 봇을 다른 채널로 끌어 옮기거나 연결을 끊은 경우다.
 */
public interface SyncBotVoiceStateUseCase {

    void sync(SyncBotVoiceStateCommand command);
}
