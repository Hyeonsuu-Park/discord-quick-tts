package io.github.phs314.quicktts.bot.identity.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.phs314.quicktts.api.QuickTtsApi;
import io.github.phs314.quicktts.bot.identity.application.port.in.AuthenticateDeviceUseCase;
import io.github.phs314.quicktts.bot.identity.application.port.in.MarkDeviceUsedUseCase;
import io.github.phs314.quicktts.bot.identity.application.port.in.command.MarkDeviceUsedCommand;
import io.github.phs314.quicktts.bot.identity.application.port.in.dto.AuthenticatedDeviceDto;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceId;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 기기 토큰으로 연결한 사용자를 알아내 스프링 시큐리티에 싣는지, 토큰이 맞지 않으면 아무것도 싣지 않고 넘기는지,
 * 마지막 사용 시각은 적을 때가 됐을 때만 적고 적지 못해도 요청을 막지 않는지 확인한다.
 */
class DeviceTokenAuthenticationFilterTest {

    private static final String TOKEN = "good-token";
    private static final String RECENTLY_USED_TOKEN = "recently-used-token";
    private static final DiscordUserId USER = new DiscordUserId(42L);
    private static final DeviceId DEVICE = new DeviceId("device-1");
    private static final AuthenticateDeviceUseCase AUTHENTICATE = query -> switch (query.rawDeviceToken()) {
        case TOKEN -> Optional.of(new AuthenticatedDeviceDto(DEVICE, USER, true));
        case RECENTLY_USED_TOKEN -> Optional.of(new AuthenticatedDeviceDto(DEVICE, USER, false));
        default -> Optional.empty();
    };

    private final List<MarkDeviceUsedCommand> marked = new ArrayList<>();
    private DeviceTokenAuthenticationFilter filter = new DeviceTokenAuthenticationFilter(AUTHENTICATE, marked::add);

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void 맞는_기기_토큰이면_연결한_사용자를_싣는다() throws Exception {
        MockFilterChain chain = filter(QuickTtsApi.BEARER_PREFIX + TOKEN);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication.isAuthenticated()).isTrue();
        assertThat(authentication.getPrincipal()).isEqualTo(USER);
        assertThat(chain.getRequest()).isNotNull();
    }

    @Test
    void 마지막_사용_시각을_적을_때가_됐으면_적는다() throws Exception {
        filter(QuickTtsApi.BEARER_PREFIX + TOKEN);

        assertThat(marked).containsExactly(new MarkDeviceUsedCommand(DEVICE));
    }

    @Test
    void 한_시간_안에_적었으면_다시_적지_않는다() throws Exception {
        filter(QuickTtsApi.BEARER_PREFIX + RECENTLY_USED_TOKEN);

        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).isEqualTo(USER);
        assertThat(marked).isEmpty();
    }

    @Test
    void 마지막_사용_시각을_적지_못해도_인증하고_넘긴다() throws Exception {
        MarkDeviceUsedUseCase failing = command -> {
            throw new IllegalStateException("DB 연결 끊김");
        };
        filter = new DeviceTokenAuthenticationFilter(AUTHENTICATE, failing);

        MockFilterChain chain = filter(QuickTtsApi.BEARER_PREFIX + TOKEN);

        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).isEqualTo(USER);
        assertThat(chain.getRequest()).isNotNull();
    }

    @Test
    void 헤더가_없으면_싣지_않고_넘긴다() throws Exception {
        assertNotSignedInButPassedOn(null);
    }

    @Test
    void Bearer_가_아니면_싣지_않고_넘긴다() throws Exception {
        assertNotSignedInButPassedOn("Basic " + TOKEN);
    }

    @Test
    void 토큰이_비었으면_싣지_않고_넘긴다() throws Exception {
        assertNotSignedInButPassedOn(QuickTtsApi.BEARER_PREFIX + " ");
    }

    @Test
    void 해제된_기기의_토큰이면_싣지_않고_넘긴다() throws Exception {
        assertNotSignedInButPassedOn(QuickTtsApi.BEARER_PREFIX + "revoked-token");
    }

    private void assertNotSignedInButPassedOn(String authorization) throws Exception {
        MockFilterChain chain = filter(authorization);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(chain.getRequest()).isNotNull();
        assertThat(marked).isEmpty();
    }

    private MockFilterChain filter(String authorization) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (authorization != null) {
            request.addHeader(HttpHeaders.AUTHORIZATION, authorization);
        }
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(request, new MockHttpServletResponse(), chain);
        return chain;
    }
}
