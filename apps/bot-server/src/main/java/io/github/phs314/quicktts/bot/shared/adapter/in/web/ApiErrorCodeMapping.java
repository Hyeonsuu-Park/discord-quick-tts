package io.github.phs314.quicktts.bot.shared.adapter.in.web;

import io.github.phs314.quicktts.api.ApiErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import java.util.Optional;

/**
 * 한 컨텍스트의 도메인 오류 코드를 클라이언트와 나누는 공개 오류 코드({@link ApiErrorCode})로 바꾸는 표 (ADR 0084).
 * 웹으로 나가는 오류가 있는 컨텍스트가 자기 {@code adapter.in.web} 에 빈으로 둔다.
 * 표는 {@code default} 없는 {@code switch} 로 적어서, 오류 코드를 더하고 표를 잊으면 컴파일되지 않게 한다.
 */
public interface ApiErrorCodeMapping {

    /** @return 공개 오류 코드. 이 컨텍스트의 코드가 아니면 빈 값 */
    Optional<String> apiCodeOf(ErrorCode code);
}
