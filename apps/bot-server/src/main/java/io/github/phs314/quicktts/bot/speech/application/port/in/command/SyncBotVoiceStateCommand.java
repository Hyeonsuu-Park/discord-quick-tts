package io.github.phs314.quicktts.bot.speech.application.port.in.command;

import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceChannel;
import java.util.Optional;

/**
 * @param to 끊겼으면 빈 값
 */
public record SyncBotVoiceStateCommand(VoiceChannel from, Optional<VoiceChannel> to) {
}
