package io.github.phs314.quicktts.bot.speech.application.port.out;

import io.github.phs314.quicktts.bot.speech.application.port.in.dto.VoiceChannelDto;
import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceChannel;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import java.util.Optional;

/**
 * 봇이 들어가 있는 서버의 채널만 볼 수 있다.
 */
public interface VoiceStatePort {

    Optional<VoiceChannelDto> findUserVoiceChannel(DiscordUserId user);

    /** 채널이 없어졌으면 빈 값이다. */
    Optional<VoiceChannelDto> findChannelDetails(VoiceChannel channel);

    /** 봇은 세지 않는다. 채널이 없어졌으면 false 다. */
    boolean hasHumanMembers(VoiceChannel channel);
}
