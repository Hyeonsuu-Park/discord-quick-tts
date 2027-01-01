package io.github.phs314.quicktts.bot.speech.domain.vo;

import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;

public record VoiceChannel(GuildId guildId, ChannelId channelId) {
}
