package io.github.phs314.quicktts.bot.speech.adapter.out.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.phs314.quicktts.bot.settings.application.port.in.dto.UserSettingsDto;
import io.github.phs314.quicktts.bot.settings.domain.SettingsErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import io.github.phs314.quicktts.bot.shared.domain.vo.VoiceId;
import io.github.phs314.quicktts.bot.speech.application.exception.UserVoiceUnavailableException;
import io.github.phs314.quicktts.bot.speech.domain.SpeechErrorCode;
import org.junit.jupiter.api.Test;

class UserVoiceSettingsAdapterTest {

    private static final DiscordUserId USER = new DiscordUserId(42L);
    private static final VoiceId SUNHI = new VoiceId("fake:sunhi");

    @Test
    void 사용자_설정의_목소리를_꺼낸다() {
        UserVoiceSettingsAdapter adapter = new UserVoiceSettingsAdapter(
                query -> new UserSettingsDto(query.user(), SUNHI, "선희"));

        assertThat(adapter.getVoiceId(USER)).isEqualTo(SUNHI);
    }

    @Test
    void settings_의_실패는_speech_의_실패로_바꾼다() {
        BusinessException settingsFailure = new BusinessException(
                SettingsErrorCode.VOICE_CHOICES_UNAVAILABLE, "목소리 목록을 받지 못했습니다.") {
        };
        UserVoiceSettingsAdapter adapter = new UserVoiceSettingsAdapter(query -> {
            throw settingsFailure;
        });

        assertThatThrownBy(() -> adapter.getVoiceId(USER))
                .isInstanceOfSatisfying(UserVoiceUnavailableException.class,
                        e -> assertThat(e.code()).isEqualTo(SpeechErrorCode.USER_VOICE_UNAVAILABLE))
                .hasCause(settingsFailure);
    }
}
