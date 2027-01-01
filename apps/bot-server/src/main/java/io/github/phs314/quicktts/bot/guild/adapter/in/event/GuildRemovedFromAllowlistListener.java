package io.github.phs314.quicktts.bot.guild.adapter.in.event;

import io.github.phs314.quicktts.bot.guild.application.port.in.LeaveNotAllowedGuildUseCase;
import io.github.phs314.quicktts.bot.guild.application.port.in.command.LeaveNotAllowedGuildCommand;
import io.github.phs314.quicktts.bot.guild.domain.event.GuildRemovedFromAllowlist;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 디스코드 서버를 허용 목록에서 뺀 트랜잭션이 커밋되면 봇을 그 서버에서 내보낸다.
 * 나가기는 되돌릴 수 없어서 트랜잭션 밖에서 한다.
 */
@Component
@RequiredArgsConstructor
public class GuildRemovedFromAllowlistListener {

    private final LeaveNotAllowedGuildUseCase leaveNotAllowedGuildUseCase;

    @TransactionalEventListener
    void leave(GuildRemovedFromAllowlist event) {
        leaveNotAllowedGuildUseCase.leaveIfNotAllowed(new LeaveNotAllowedGuildCommand(event.guildId()));
    }
}
