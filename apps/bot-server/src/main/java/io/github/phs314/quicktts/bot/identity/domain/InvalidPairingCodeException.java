package io.github.phs314.quicktts.bot.identity.domain;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;

public class InvalidPairingCodeException extends BusinessException {

    public InvalidPairingCodeException() {
        super(IdentityErrorCode.INVALID_PAIRING_CODE,
                "연결 코드가 없거나 만료되었습니다. 디스코드에서 /연결 을 다시 입력해 주세요.");
    }
}
