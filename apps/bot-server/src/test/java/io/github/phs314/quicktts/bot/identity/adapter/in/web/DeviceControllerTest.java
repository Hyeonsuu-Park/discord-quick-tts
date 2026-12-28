package io.github.phs314.quicktts.bot.identity.adapter.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.phs314.quicktts.api.ApiErrorCode;
import io.github.phs314.quicktts.api.QuickTtsApi;
import io.github.phs314.quicktts.bot.config.SecurityConfig;
import io.github.phs314.quicktts.bot.identity.application.port.in.AuthenticateDeviceUseCase;
import io.github.phs314.quicktts.bot.identity.application.port.in.MarkDeviceUsedUseCase;
import io.github.phs314.quicktts.bot.identity.application.port.in.RegisterDeviceUseCase;
import io.github.phs314.quicktts.bot.identity.domain.InvalidPairingCodeException;
import io.github.phs314.quicktts.bot.shared.adapter.in.web.ApiErrorCodes;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 기기 등록 오류 코드를 확인한다. 실제 MVC, JSON 설정과 보안 설정(ADR 0031)을 올리므로,
 * 기기 등록이 토큰 없이 열려 있는지도 함께 본다. 유스케이스만 Mockito 로 바꾼다.
 */
@WebMvcTest(DeviceController.class)
@Import({SecurityConfig.class, SimpleMeterRegistry.class, ApiErrorCodes.class, IdentityApiErrorCodeMapping.class})
class DeviceControllerTest {

    @Autowired
    MockMvc mockMvc;

    /** 보안 설정의 인증 실패, 사용량 제한 감사 기록이 쓴다. */
    @MockitoBean
    AuditPort auditPort;

    @MockitoBean
    RegisterDeviceUseCase registerDevice;

    /** 보안 설정의 기기 토큰 인증 필터가 쓴다. 이 테스트의 요청은 토큰을 싣지 않는다. */
    @MockitoBean
    AuthenticateDeviceUseCase authenticateDevice;

    @MockitoBean
    MarkDeviceUsedUseCase markDeviceUsed;

    @Test
    void 없거나_만료된_연결_코드면_400_과_invalid_pairing_code() throws Exception {
        willThrow(new InvalidPairingCodeException()).given(registerDevice).register(any());

        mockMvc.perform(post(QuickTtsApi.DEVICES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pairingCode\":\"ABCD-EFGH\",\"deviceName\":\"내 PC\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ApiErrorCode.INVALID_PAIRING_CODE));
    }
}
