package io.github.phs314.quicktts.bot.identity.adapter.in.web;

import io.github.phs314.quicktts.api.ApiErrorCode;
import io.github.phs314.quicktts.bot.identity.domain.IdentityErrorCode;
import io.github.phs314.quicktts.bot.shared.adapter.in.web.ApiErrorCodeMapping;
import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** identity 의 오류 코드를 공개 오류 코드로 바꾼다 (ADR 0084). */
@Component
class IdentityApiErrorCodeMapping implements ApiErrorCodeMapping {

    @Override
    public Optional<String> apiCodeOf(ErrorCode code) {
        return code instanceof IdentityErrorCode identity ? Optional.of(apiCodeOf(identity)) : Optional.empty();
    }

    private static String apiCodeOf(IdentityErrorCode code) {
        return switch (code) {
            case INVALID_PAIRING_CODE -> ApiErrorCode.INVALID_PAIRING_CODE;
        };
    }
}
