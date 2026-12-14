package io.github.phs314.quicktts.bot.identity.application.port.in;

import io.github.phs314.quicktts.bot.identity.application.port.in.dto.AuthenticatedDeviceDto;
import io.github.phs314.quicktts.bot.identity.application.port.in.query.AuthenticateDeviceQuery;
import java.util.Optional;

/**
 * 기기 토큰으로 그 PC 와 PC 를 연결한 디스코드 사용자를 찾는다. 웹 요청마다 기기 토큰 인증 필터가 부른다 (ADR 0031).
 * 토큰이 없거나 틀리면 예외 대신 빈 값을 돌려주고, 막는 일은 보안 설정이 한다 ({@link AuthenticateDeviceQuery}).
 * 조회라서 아무것도 바꾸지 않는다. 마지막 사용 시각은 {@link MarkDeviceUsedUseCase} 가 적는다 (ADR 0082).
 */
public interface AuthenticateDeviceUseCase {

    Optional<AuthenticatedDeviceDto> authenticate(AuthenticateDeviceQuery query);
}
