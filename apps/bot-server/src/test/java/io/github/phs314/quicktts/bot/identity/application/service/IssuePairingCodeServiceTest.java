package io.github.phs314.quicktts.bot.identity.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.phs314.quicktts.bot.identity.application.port.in.command.IssuePairingCodeCommand;
import io.github.phs314.quicktts.bot.identity.application.port.in.dto.IssuedPairingCodeDto;
import io.github.phs314.quicktts.bot.identity.application.port.out.FakePairingPort;
import io.github.phs314.quicktts.bot.identity.domain.Pairing;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.FakeAuditPort;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class IssuePairingCodeServiceTest {

    private static final DiscordUserId USER = new DiscordUserId(42L);
    private static final Instant NOW = Instant.parse("2026-10-05T00:00:00Z");

    private final FakePairingPort pairings = new FakePairingPort();
    private final FakeAuditPort audit = new FakeAuditPort();
    private final IssuePairingCodeService service =
            new IssuePairingCodeService(pairings, Clock.fixed(NOW, ZoneOffset.UTC), audit);

    @Test
    void 발급한_연결_코드는_받은_사용자의_것으로_저장된다() {
        IssuedPairingCodeDto issued = service.issue(new IssuePairingCodeCommand(USER));

        assertThat(pairings.saved()).containsOnlyKeys(issued.code());
        Pairing saved = pairings.saved().get(issued.code());
        assertThat(saved.userId()).isEqualTo(USER);
        assertThat(saved.isExpired(NOW)).isFalse();
        assertThat(issued.validFor()).isEqualTo(Pairing.VALID_FOR);
        // 연결 코드는 비밀이라 감사 기록에 넣지 않는다.
        assertThat(audit.recorded()).containsExactly(AuditEvent.success("pairing-code.issued").by(USER));
    }
}
