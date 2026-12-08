package io.github.phs314.quicktts.bot.shared.adapter;

/**
 * 요청을 받은 입력 어댑터가 SLF4J MDC 에 싣고, 로그를 쓰는 어댑터가 꺼내 쓰는 키.
 * 입력 쪽 정보(보낸 곳 IP 등)를 유스케이스를 거치지 않고 로그에 붙이려고 둔다 (ADR 0080).
 */
public final class MdcKeys {

    /** 요청을 보낸 곳의 IP. 웹 요청일 때만 있다. */
    public static final String CLIENT_IP = "client.ip";

    private MdcKeys() {
    }
}
