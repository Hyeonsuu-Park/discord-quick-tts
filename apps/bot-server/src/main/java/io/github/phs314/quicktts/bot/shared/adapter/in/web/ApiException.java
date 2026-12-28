package io.github.phs314.quicktts.bot.shared.adapter.in.web;

import io.github.phs314.quicktts.api.ApiErrorCode;
import java.util.Objects;
import org.springframework.http.HttpStatus;

/**
 * 유스케이스에 닿기 전에 웹 어댑터가 스스로 막은 요청(인증 실패, 사용량 제한). 도메인의 실패가 아니라서
 * {@code BusinessException} 이 아니고, HTTP 상태와 공개 오류 코드({@link ApiErrorCode})를 바로 가진다 (ADR 0084).
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String apiCode;

    protected ApiException(HttpStatus status, String apiCode, String message) {
        super(message);
        this.status = Objects.requireNonNull(status);
        this.apiCode = Objects.requireNonNull(apiCode);
    }

    public HttpStatus status() {
        return status;
    }

    public String apiCode() {
        return apiCode;
    }
}
