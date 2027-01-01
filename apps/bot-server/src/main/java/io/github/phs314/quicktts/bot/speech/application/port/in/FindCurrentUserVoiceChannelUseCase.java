package io.github.phs314.quicktts.bot.speech.application.port.in;

import io.github.phs314.quicktts.bot.speech.application.port.in.dto.VoiceChannelDto;
import io.github.phs314.quicktts.bot.speech.application.port.in.query.FindCurrentUserVoiceChannelQuery;
import java.util.Optional;

public interface FindCurrentUserVoiceChannelUseCase {

    /** 봇이 있는 서버의 음성 채널에 없으면 비어 있다. */
    Optional<VoiceChannelDto> findCurrentUserVoiceChannel(FindCurrentUserVoiceChannelQuery query);
}
