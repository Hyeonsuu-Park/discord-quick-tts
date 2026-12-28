package io.github.phs314.quicktts.bot.shared.adapter.in.web;

import io.github.phs314.quicktts.api.ApiErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.SharedErrorCode;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 예상한 실패를 클라이언트가 받을 공개 오류 코드로 바꾼다. 공유 커널의 코드는 여기서, 컨텍스트의 코드는 {@link ApiErrorCodeMapping} 들이 안다.
 */
@Component
@RequiredArgsConstructor
public class ApiErrorCodes {

    private static final Logger log = LoggerFactory.getLogger(ApiErrorCodes.class);

    private final List<ApiErrorCodeMapping> mappings;

    public String of(BusinessException e) {
        ErrorCode code = e.code();
        if (code instanceof SharedErrorCode shared) {
            return apiCodeOf(shared);
        }
        return mappings.stream()
                .map(mapping -> mapping.apiCodeOf(code))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseGet(() -> unmapped(code));
    }

    private static String apiCodeOf(SharedErrorCode code) {
        return switch (code) {
            case INVALID_VALUE -> ApiErrorCode.INVALID_VALUE;
        };
    }

    /** 웹으로 나가지 않는다고 본 컨텍스트의 오류가 나갔다. 우리 버그라서 로그를 남기고 예상하지 못한 실패로 알린다. */
    private static String unmapped(ErrorCode code) {
        log.error("공개 오류 코드로 바꾸는 표가 없는 오류입니다: {}.{}", code.getClass().getSimpleName(), code.name());
        return ApiErrorCode.UNEXPECTED_FAILURE;
    }
}
