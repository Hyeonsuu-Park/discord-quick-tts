package io.github.phs314.quicktts.bot.guild.application.port.in;

/**
 * 봇이 이미 들어가 있거나 처음 초대된 디스코드 서버에서 나가지 않게, 빈 허용 목록을 지금 서버들로 한 번만 채운다.
 * 허용 목록을 쓰지 않으면 아무것도 하지 않는다.
 */
public interface SeedAllowlistUseCase {

    /**
     * 켜질 때와 초대받았을 때, 허용되지 않은 디스코드 서버에서 나가기보다 먼저 부른다. 하나라도 넣지 못하면 하나도 넣지 않는다.
     * 채운 적이 있으면, 봇 주인이 모두 빼서 비어 있어도 다시 채우지 않는다.
     */
    void seedIfNeeded();
}
