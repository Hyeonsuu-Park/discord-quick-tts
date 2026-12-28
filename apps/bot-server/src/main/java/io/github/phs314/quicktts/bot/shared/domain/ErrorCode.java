package io.github.phs314.quicktts.bot.shared.domain;

/**
 * 예상한 실패 하나를 가리키는 도메인의 오류 코드. 컨텍스트마다 {@code <컨텍스트>ErrorCode} enum 으로 구현한다 (ADR 0084).
 * 클라이언트와 나누는 공개 오류 코드가 아니다. 공개 코드로 바꾸는 일은 웹 어댑터가 한다.
 */
public interface ErrorCode {

    /** 실패의 종류. 인바운드 어댑터는 이것으로 응답 모양을 정한다. */
    ErrorKind kind();

    /** 로그에 남길 이름. enum 상수 이름이다. */
    String name();
}
