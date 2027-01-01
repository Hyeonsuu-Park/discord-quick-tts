package io.github.phs314.quicktts.bot.guild.application.port.in;

import io.github.phs314.quicktts.bot.guild.application.port.in.command.LeaveNotAllowedGuildCommand;

/**
 * 허용 목록을 쓰지 않으면 아무것도 하지 않는다.
 */
public interface LeaveNotAllowedGuildUseCase {

    void leaveIfNotAllowed(LeaveNotAllowedGuildCommand command);
}
