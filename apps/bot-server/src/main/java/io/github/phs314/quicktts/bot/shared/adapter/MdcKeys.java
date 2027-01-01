package io.github.phs314.quicktts.bot.shared.adapter;

/**
 * 입력 쪽 정보(보낸 곳 IP 등)를 유스케이스를 거치지 않고 로그에 붙이려고 둔다.
 */
public final class MdcKeys {

    /** 웹 요청일 때만 있다. */
    public static final String CLIENT_IP = "client.ip";

    private MdcKeys() {
    }
}
