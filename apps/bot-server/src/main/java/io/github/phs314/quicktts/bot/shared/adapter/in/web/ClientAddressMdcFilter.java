package io.github.phs314.quicktts.bot.shared.adapter.in.web;

import io.github.phs314.quicktts.bot.shared.adapter.MdcKeys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 보안 필터보다 먼저 돌아서 인증 실패와 사용량 제한의 감사 로그에도 IP 가 붙는다.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ClientAddressMdcFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        try (MDC.MDCCloseable ignored = MDC.putCloseable(MdcKeys.CLIENT_IP, ClientAddress.of(request))) {
            chain.doFilter(request, response);
        }
    }
}
