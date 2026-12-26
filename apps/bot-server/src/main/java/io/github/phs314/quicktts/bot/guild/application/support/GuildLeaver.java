package io.github.phs314.quicktts.bot.guild.application.support;

import io.github.phs314.quicktts.bot.guild.application.port.out.JoinedGuildPort;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 허용 목록에 없는 디스코드 서버에서 나가고, 디스코드가 답한 결과를 감사 기록으로 남긴다 (ADR 0081, ADR 0083).
 * 나갈지는 부르는 서비스가 정한다. 나가지 못한 서버는 다음 번 맞추기({@code LeaveAllNotAllowedGuildsService})가 다시 시도한다.
 */
@Component
@RequiredArgsConstructor
public class GuildLeaver {

    private final JoinedGuildPort joinedGuildPort;
    private final AuditPort auditPort;

    /** 디스코드의 답을 기다리지 않는다. 봇이 이미 없는 서버면 아무것도 남기지 않는다. */
    public void leaveNotAllowed(GuildId guildId) {
        joinedGuildPort.leaveWithNotice(guildId).whenComplete((left, failure) -> {
            if (failure != null) {
                auditPort.record(aboutNotAllowed(AuditEvent.failure("guild.leave-failed").bySystem(), guildId));
            } else if (left) {
                auditPort.record(aboutNotAllowed(AuditEvent.success("guild.left"), guildId));
            }
        });
    }

    private static AuditEvent aboutNotAllowed(AuditEvent event, GuildId guildId) {
        return event.with("guild", guildId.value()).with("reason", "not-allowed");
    }
}
