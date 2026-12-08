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
 * 요청을 보낸 곳의 IP 를 요청이 끝날 때까지 MDC({@link MdcKeys#CLIENT_IP})에 실어 둔다 (ADR 0080).
 * 감사 로그가 유스케이스를 거치지 않고 IP 를 붙일 수 있게 한다. 보안 필터보다 먼저 돌아서 인증 실패와 사용량 제한에도 붙는다.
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
