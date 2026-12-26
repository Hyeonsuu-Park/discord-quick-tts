package io.github.phs314.quicktts.bot.guild.application.port.out;

import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/**
 * 디스코드 대신 쓰는 대역. 봇이 들어가 있는 디스코드 서버를 들고 있고, 나가면 목록에서 빠지고 {@link #left()} 에 남는다.
 * 결과는 바로 끝나 있다.
 */
public class FakeJoinedGuildPort implements JoinedGuildPort {

    private final List<GuildId> joined = new ArrayList<>();
    private final List<GuildId> left = new ArrayList<>();
    private boolean failing;

    public FakeJoinedGuildPort(GuildId... joined) {
        this.joined.addAll(List.of(joined));
    }

    /** 봇이 그 디스코드 서버에 초대된다. */
    public void join(GuildId guildId) {
        joined.add(guildId);
    }

    /** true 면 디스코드가 나가기를 거절한다. 봇은 그대로 남는다. */
    public void setFailing(boolean failing) {
        this.failing = failing;
    }

    /** 봇이 나간 디스코드 서버들, 나간 순서대로. */
    public List<GuildId> left() {
        return List.copyOf(left);
    }

    @Override
    public List<GuildId> joinedGuilds() {
        return List.copyOf(joined);
    }

    @Override
    public CompletionStage<Boolean> leaveWithNotice(GuildId guildId) {
        if (failing) {
            return CompletableFuture.failedFuture(new IllegalStateException("디스코드 오류"));
        }
        boolean wasJoined = joined.remove(guildId);
        if (wasJoined) {
            left.add(guildId);
        }
        return CompletableFuture.completedFuture(wasJoined);
    }
}
