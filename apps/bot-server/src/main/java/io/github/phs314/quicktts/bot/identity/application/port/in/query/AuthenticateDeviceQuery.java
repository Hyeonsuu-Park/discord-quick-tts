package io.github.phs314.quicktts.bot.identity.application.port.in.query;

/**
 * @param rawDeviceToken 빈 값이나 틀린 모양도 실패로 돌려주려고 값 객체 대신 원문을 받는다
 */
public record AuthenticateDeviceQuery(String rawDeviceToken) {
}
