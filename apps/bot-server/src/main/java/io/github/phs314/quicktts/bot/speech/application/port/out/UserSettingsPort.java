package io.github.phs314.quicktts.bot.speech.application.port.out;

import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import io.github.phs314.quicktts.bot.speech.domain.UserSettings;
import java.util.Optional;

public interface UserSettingsPort {

    /** 아무것도 바꾼 적 없는 사용자면 비어 있다. */
    Optional<UserSettings> find(DiscordUserId user);

    void save(UserSettings settings);
}
