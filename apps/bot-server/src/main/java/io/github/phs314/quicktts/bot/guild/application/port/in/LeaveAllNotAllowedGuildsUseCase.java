package io.github.phs314.quicktts.bot.guild.application.port.in;

/**
 * 봇이 허용 목록에 없는 디스코드 서버에 남아 있지 않게 한다. 허용 목록을 쓰지 않으면 아무것도 하지 않는다.
 */
public interface LeaveAllNotAllowedGuildsUseCase {

    /**
     * 봇이 들어가 있는 모든 디스코드 서버를 허용 목록에 맞춘다. 켜질 때와 그 뒤 주기적으로 부르고, 몇 번을 불러도 결과가 같다 (ADR 0083).
     * 꺼져 있는 동안 초대된 곳, 이벤트를 놓친 곳, 나가기에 실패한 곳이 여기서 걸린다.
     * 허용 목록을 아직 처음 채우지 않았으면 아무 데서도 나가지 않는다.
     */
    void leaveAllNotAllowed();
}
