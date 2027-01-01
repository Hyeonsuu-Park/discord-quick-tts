package io.github.phs314.quicktts.bot.identity.adapter.in.web;

import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * 응답은 직접 쓰지 않고 스프링 MVC 의 예외 처리에 넘겨서, 다른 실패와 같은 오류 응답 모양이 된다.
 */
@RequiredArgsConstructor
public class DeviceTokenAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final HandlerExceptionResolver handlerExceptionResolver;
    private final AuditPort auditPort;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException authException) {
        // 유스케이스에 닿기 전에 막힌 보안 사건이라 여기서 남긴다.
        auditPort.record(AuditEvent.failure("device-token.rejected")
                .with("path", request.getRequestURI())
                .with("token-sent", request.getHeader(HttpHeaders.AUTHORIZATION) != null));
        handlerExceptionResolver.resolveException(request, response, null, new InvalidDeviceTokenException());
    }
}
