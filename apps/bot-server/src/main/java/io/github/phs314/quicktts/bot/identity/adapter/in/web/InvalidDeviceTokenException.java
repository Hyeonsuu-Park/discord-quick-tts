package io.github.phs314.quicktts.bot.identity.adapter.in.web;

import io.github.phs314.quicktts.api.ApiErrorCode;
import io.github.phs314.quicktts.bot.shared.adapter.in.web.ApiException;
import org.springframework.http.HttpStatus;

/**
 * 기기 토큰이 필요한 요청에 토큰이 없거나 해제된 기기의 토큰일 때 쓴다. 웹 공통 예외 처리가 401 로 바꾼다.
 */
class InvalidDeviceTokenException extends ApiException {

    InvalidDeviceTokenException() {
        super(HttpStatus.UNAUTHORIZED, ApiErrorCode.INVALID_DEVICE_TOKEN, "기기 토큰이 없거나 연결이 해제된 기기입니다.");
    }
}
