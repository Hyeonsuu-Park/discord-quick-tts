package io.github.phs314.quicktts.bot.shared.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.phs314.quicktts.api.ApiErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.ErrorKind;
import io.github.phs314.quicktts.bot.shared.domain.InvalidDomainValueException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ApiErrorCodesTest {

    private enum MappedCode implements ErrorCode {
        SOMETHING_WRONG;

        @Override
        public ErrorKind kind() {
            return ErrorKind.FAILED_PRECONDITION;
        }
    }

    private enum UnmappedCode implements ErrorCode {
        SOMETHING_WRONG;

        @Override
        public ErrorKind kind() {
            return ErrorKind.FAILED_PRECONDITION;
        }
    }

    private final ApiErrorCodes apiErrorCodes = new ApiErrorCodes(List.of(
            code -> Optional.empty(),
            code -> code instanceof MappedCode ? Optional.of("something-wrong") : Optional.empty()));

    @Test
    void 공유_커널의_오류_코드는_표_없이_바꾼다() {
        assertThat(apiErrorCodes.of(new InvalidDomainValueException("문장이 비어 있습니다."))).isEqualTo(ApiErrorCode.INVALID_VALUE);
    }

    @Test
    void 컨텍스트의_오류_코드는_그_컨텍스트의_표로_바꾼다() {
        assertThat(apiErrorCodes.of(failure(MappedCode.SOMETHING_WRONG))).isEqualTo("something-wrong");
    }

    @Test
    void 표가_없는_오류_코드는_예상하지_못한_실패로_알린다() {
        assertThat(apiErrorCodes.of(failure(UnmappedCode.SOMETHING_WRONG))).isEqualTo(ApiErrorCode.UNEXPECTED_FAILURE);
    }

    private static BusinessException failure(ErrorCode code) {
        return new BusinessException(code, "실패했습니다.") {
        };
    }
}
