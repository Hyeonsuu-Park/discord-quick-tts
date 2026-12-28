package io.github.phs314.quicktts.bot.shared.adapter.in.web;

import io.github.phs314.quicktts.api.ApiErrorCode;
import org.springframework.http.HttpStatus;

/** 사용량 제한을 넘은 요청. 웹 공통 예외 처리가 429 로 바꾼다. */
class TooManyRequestsException extends ApiException {

    TooManyRequestsException(long retryAfterSeconds) {
        super(HttpStatus.TOO_MANY_REQUESTS, ApiErrorCode.TOO_MANY_REQUESTS,
                "요청을 너무 많이 보냈습니다. " + retryAfterSeconds + "초 뒤에 다시 보내 주세요.");
    }
}
