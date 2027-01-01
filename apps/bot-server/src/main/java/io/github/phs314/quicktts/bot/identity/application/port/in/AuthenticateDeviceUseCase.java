package io.github.phs314.quicktts.bot.identity.application.port.in;

import io.github.phs314.quicktts.bot.identity.application.port.in.dto.AuthenticatedDeviceDto;
import io.github.phs314.quicktts.bot.identity.application.port.in.query.AuthenticateDeviceQuery;
import java.util.Optional;

/**
 * 토큰이 없거나 틀리면 예외 대신 빈 값을 돌려준다.
 * 조회라서 아무것도 바꾸지 않는다. 마지막 사용 시각은 {@link MarkDeviceUsedUseCase} 가 적는다.
 */
public interface AuthenticateDeviceUseCase {

    Optional<AuthenticatedDeviceDto> authenticate(AuthenticateDeviceQuery query);
}
