package io.github.phs314.quicktts.bot.guild.adapter.in.scheduling;

import io.github.phs314.quicktts.bot.guild.application.port.in.LeaveAllNotAllowedGuildsUseCase;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 봇이 들어가 있는 디스코드 서버(실제 상태)를 허용 목록(있어야 할 상태)에 주기적으로 맞춘다 (ADR 0083).
 * 초대와 허용 목록에서 빼기는 이벤트로 바로 처리하고, 여기서는 이벤트를 놓쳤거나 나가기에 실패한 서버를 다시 처리한다.
 */
@Component
@RequiredArgsConstructor
public class GuildReconciliationScheduler {

    private final LeaveAllNotAllowedGuildsUseCase leaveAllNotAllowedGuildsUseCase;

    /** 켜질 때는 허용 목록을 채운 다음 {@code GuildJoinListener} 가 맞추므로, 처음에도 간격만큼 기다린다. */
    @Scheduled(initialDelay = 10, fixedDelay = 10, timeUnit = TimeUnit.MINUTES)
    void reconcile() {
        leaveAllNotAllowedGuildsUseCase.leaveAllNotAllowed();
    }
}
