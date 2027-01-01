package io.github.phs314.quicktts.bot.guild.adapter.in.event;

import io.github.phs314.quicktts.bot.guild.application.port.in.LeaveNotAllowedGuildUseCase;
import io.github.phs314.quicktts.bot.guild.application.port.in.command.LeaveNotAllowedGuildCommand;
import io.github.phs314.quicktts.bot.guild.domain.event.GuildRemovedFromAllowlist;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 나가기는 되돌릴 수 없어서 목록에서 뺀 트랜잭션이 커밋된 뒤에 한다.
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
