package io.github.phs314.quicktts.bot.identity.application.port.in;

import io.github.phs314.quicktts.bot.identity.application.port.in.command.IssuePairingCodeCommand;
import io.github.phs314.quicktts.bot.identity.application.port.in.dto.IssuedPairingCodeDto;

public interface IssuePairingCodeUseCase {

    IssuedPairingCodeDto issue(IssuePairingCodeCommand command);
}
