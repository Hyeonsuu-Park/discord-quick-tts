package io.github.phs314.quicktts.bot.speech.application.port.out;

import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import io.github.phs314.quicktts.bot.shared.domain.vo.VoiceId;

public interface UserVoicePort {

    /**
     * 고른 목소리. 고른 적이 없거나 더 이상 없는 목소리면 기본 목소리.
     *
     * @throws io.github.phs314.quicktts.bot.speech.application.exception.UserVoiceUnavailableException
     *         읽을 목소리를 알아내지 못했을 때
     */
    VoiceId getVoiceId(DiscordUserId user);
}
