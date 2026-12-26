package io.github.phs314.quicktts.bot.guild.application.support;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.phs314.quicktts.bot.guild.application.port.out.JoinedGuildPort;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.FakeAuditPort;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import org.junit.jupiter.api.Test;

/** 디스코드가 답한 결과대로 감사 기록을 남기는지 본다. 답은 테스트가 {@link #answer} 로 정한다. */
class GuildLeaverTest {

    private static final GuildId GUILD = new GuildId(3L);

    private final CompletableFuture<Boolean> answer = new CompletableFuture<>();
    private final FakeAuditPort audit = new FakeAuditPort();
    private final GuildLeaver leaver = new GuildLeaver(new JoinedGuildPort() {

        @Override
        public List<GuildId> joinedGuilds() {
            return List.of(GUILD);
        }

        @Override
        public CompletionStage<Boolean> leaveWithNotice(GuildId guildId) {
            return answer;
        }
    }, audit);

    @Test
    void 디스코드가_답한_뒤에야_나갔다고_남긴다() {
        leaver.leaveNotAllowed(GUILD);
        assertThat(audit.recorded()).isEmpty();

        answer.complete(true);

        assertThat(audit.recorded()).containsExactly(
                AuditEvent.success("guild.left").with("guild", 3L).with("reason", "not-allowed"));
    }

    @Test
    void 나가지_못하면_실패로_남긴다() {
        leaver.leaveNotAllowed(GUILD);

        answer.completeExceptionally(new IllegalStateException("디스코드 오류"));

        assertThat(audit.recorded()).containsExactly(
                AuditEvent.failure("guild.leave-failed").bySystem().with("guild", 3L).with("reason", "not-allowed"));
    }

    @Test
    void 봇이_이미_없는_서버면_아무것도_남기지_않는다() {
        leaver.leaveNotAllowed(GUILD);

        answer.complete(false);

        assertThat(audit.recorded()).isEmpty();
    }
}
