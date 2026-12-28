package io.github.phs314.quicktts.bot.speech.adapter.out.settings;

import io.github.phs314.quicktts.bot.settings.application.port.in.GetUserSettingsUseCase;
import io.github.phs314.quicktts.bot.settings.application.port.in.query.GetUserSettingsQuery;
import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import io.github.phs314.quicktts.bot.shared.domain.vo.VoiceId;
import io.github.phs314.quicktts.bot.speech.application.exception.UserVoiceUnavailableException;
import io.github.phs314.quicktts.bot.speech.application.port.out.UserVoicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * settings 에 사용자 설정을 물어 읽을 목소리를 꺼낸다 (ADR 0040).
 */
@Component
@RequiredArgsConstructor
public class UserVoiceSettingsAdapter implements UserVoicePort {

    private final GetUserSettingsUseCase getUserSettingsUseCase;

    @Override
    public VoiceId getVoiceId(DiscordUserId user) {
        try {
            return getUserSettingsUseCase.getUserSettings(new GetUserSettingsQuery(user)).voiceId();
        } catch (BusinessException e) {
            // settings 의 오류 코드가 speech 밖으로 새지 않게 speech 의 실패로 바꾼다 (ADR 0084).
            throw new UserVoiceUnavailableException(e);
        }
    }
}
