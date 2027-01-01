package io.github.phs314.quicktts.bot.shared.domain;

/**
 * 클라이언트와 나누는 공개 오류 코드가 아니다. 공개 코드로 바꾸는 일은 웹 어댑터가 한다.
 */
public interface ErrorCode {

    ErrorKind kind();

    /** 로그에 남길 이름. enum 상수 이름이다. */
    String name();
}
