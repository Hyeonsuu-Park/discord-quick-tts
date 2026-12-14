package io.github.phs314.quicktts.bot.identity.adapter.in.web;

import io.github.phs314.quicktts.api.QuickTtsApi;
import io.github.phs314.quicktts.bot.identity.application.port.in.AuthenticateDeviceUseCase;
import io.github.phs314.quicktts.bot.identity.application.port.in.MarkDeviceUsedUseCase;
import io.github.phs314.quicktts.bot.identity.application.port.in.command.MarkDeviceUsedCommand;
import io.github.phs314.quicktts.bot.identity.application.port.in.dto.AuthenticatedDeviceDto;
import io.github.phs314.quicktts.bot.identity.application.port.in.query.AuthenticateDeviceQuery;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * {@code Authorization: Bearer <기기 토큰>} 으로 그 PC 를 연결한 디스코드 사용자를 알아내 스프링 시큐리티에 알린다 (ADR 0031).
 * 사용자는 {@link DiscordUserId} 로 실어서, 컨트롤러는 {@code @AuthenticationPrincipal DiscordUserId} 로 받는다.
 * 토큰이 없거나 틀리면 아무것도 싣지 않고 넘긴다. 막는 일은 보안 설정의 경로 규칙이 한다.
 * 인증(조회)과 마지막 사용 시각 적기(명령)는 다른 유스케이스다. 적을 때가 됐을 때만 적고, 적지 못해도 요청은 막지 않는다 (ADR 0082).
 */
@RequiredArgsConstructor
public class DeviceTokenAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(DeviceTokenAuthenticationFilter.class);

    private final AuthenticateDeviceUseCase authenticateDeviceUseCase;
    private final MarkDeviceUsedUseCase markDeviceUsedUseCase;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Optional<String> token = bearerToken(request.getHeader(HttpHeaders.AUTHORIZATION));
        if (token.isPresent()) {
            AuthenticateDeviceQuery query = new AuthenticateDeviceQuery(token.get());
            Optional<AuthenticatedDeviceDto> device = authenticateDeviceUseCase.authenticate(query);
            device.ifPresent(this::markUsedIfDue);
            device.map(AuthenticatedDeviceDto::userId).ifPresent(DeviceTokenAuthenticationFilter::signIn);
        }
        chain.doFilter(request, response);
    }

    /** 마지막 사용 시각은 오래 안 쓴 PC 를 가려내는 참고 값이라, 적지 못해도 사용자의 요청은 그대로 처리한다. */
    private void markUsedIfDue(AuthenticatedDeviceDto device) {
        if (!device.needsLastUsedUpdate()) {
            return;
        }
        try {
            markDeviceUsedUseCase.markUsed(new MarkDeviceUsedCommand(device.deviceId()));
        } catch (RuntimeException e) {
            log.warn("기기 {} 의 마지막 사용 시각을 적지 못했습니다.", device.deviceId().value(), e);
        }
    }

    private static void signIn(DiscordUserId userId) {
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(userId, null, List.of());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    private static Optional<String> bearerToken(String authorization) {
        if (authorization == null || !authorization.startsWith(QuickTtsApi.BEARER_PREFIX)) {
            return Optional.empty();
        }
        String token = authorization.substring(QuickTtsApi.BEARER_PREFIX.length()).strip();
        return token.isEmpty() ? Optional.empty() : Optional.of(token);
    }
}
