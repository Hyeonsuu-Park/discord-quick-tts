package io.github.phs314.quicktts.bot.speech.application.port.in.dto;

import io.github.phs314.quicktts.bot.speech.domain.vo.VoiceChannel;

/**
 * 규칙에 쓰이지 않는 화면용 값이라 도메인이 아니라 조회 결과로 둔다.
 *
 * @param guildIconUrl 아이콘이 없는 서버면 null
 */
public record VoiceChannelDto(VoiceChannel channel, String guildName, String guildIconUrl, String channelName) {
}
