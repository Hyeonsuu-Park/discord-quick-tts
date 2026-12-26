package io.github.phs314.quicktts.bot.guild.adapter.out.discord;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.phs314.quicktts.bot.guild.application.port.out.JoinedGuildPort;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;
import net.dv8tion.jda.api.requests.ErrorResponse;
import net.dv8tion.jda.api.sharding.ShardManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * JDA 로 봇이 들어가 있는 디스코드 서버를 보고, 안내 메시지를 남긴 뒤 나간다.
 * 디스코드 이벤트 스레드에서도 불리므로 디스코드의 답을 기다리며 스레드를 막지 않는다.
 */
@Component
@RequiredArgsConstructor
public class JoinedGuildDiscordAdapter implements JoinedGuildPort {

    private static final Logger log = LoggerFactory.getLogger(JoinedGuildDiscordAdapter.class);

    private final ShardManager shardManager;

    /** 안내를 보낸 서버. 나가지 못해 여러 번 다시 시도해도 같은 안내가 그 서버에 쌓이지 않게 하루에 한 번만 보낸다. */
    private final Cache<GuildId, Boolean> recentlyNoticed = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofDays(1))
            .build();

    @Override
    public List<GuildId> joinedGuilds() {
        return shardManager.getGuilds().stream().map(guild -> new GuildId(guild.getIdLong())).toList();
    }

    @Override
    public CompletionStage<Boolean> leaveWithNotice(GuildId guildId) {
        Guild guild = shardManager.getGuildById(guildId.value());
        if (guild == null) {
            return CompletableFuture.completedFuture(false);
        }
        // JDA 가 그 자리에서 던지는 예외도 결과로 넘어가게 모두 thenCompose 안에서 부른다. 안내가 실패해도 나가는 건 해야 한다.
        return CompletableFuture.completedFuture(guild)
                .thenCompose(target -> sendNoticeOnce(target, guildId))
                .exceptionally(noticeFailure -> null)
                .thenCompose(ignored -> leave(guild, guildId))
                .whenComplete((left, failure) -> {
                    if (failure != null) {
                        log.warn("디스코드 서버 {} 에서 나가지 못했습니다.", guildId.value(), failure);
                    }
                });
    }

    private CompletableFuture<Void> sendNoticeOnce(Guild guild, GuildId guildId) {
        GuildMessageChannel channel = noticeChannel(guild);
        if (channel == null || recentlyNoticed.asMap().putIfAbsent(guildId, Boolean.TRUE) != null) {
            return CompletableFuture.completedFuture(null);
        }
        return channel.sendMessage(notice(guild)).submit().thenApply(sent -> null);
    }

    /** 캐시에는 남아 있어도 디스코드가 모르는 서버라고 하면 이미 나간 것이다. */
    private CompletableFuture<Boolean> leave(Guild guild, GuildId guildId) {
        return guild.leave().submit().handle((ignored, failure) -> {
            if (failure == null) {
                // 다시 초대되면 안내도 다시 보낸다.
                recentlyNoticed.invalidate(guildId);
                return CompletableFuture.completedFuture(true);
            }
            return isUnknownGuild(failure)
                    ? CompletableFuture.completedFuture(false)
                    : CompletableFuture.<Boolean>failedFuture(failure);
        }).thenCompose(result -> result);
    }

    private static boolean isUnknownGuild(Throwable failure) {
        return failure instanceof ErrorResponseException response
                && response.getErrorResponse() == ErrorResponse.UNKNOWN_GUILD;
    }

    /** 시스템 메시지 채널, 없으면 기본 채널. 봇이 글을 쓸 수 없으면 null. */
    private static GuildMessageChannel noticeChannel(Guild guild) {
        GuildMessageChannel system = guild.getSystemChannel();
        if (system != null && system.canTalk()) {
            return system;
        }
        GuildMessageChannel fallback = guild.getDefaultChannel() instanceof GuildMessageChannel channel ? channel : null;
        return fallback != null && fallback.canTalk() ? fallback : null;
    }

    private static String notice(Guild guild) {
        return "Quick TTS 봇은 아직 허용된 디스코드 서버에서만 쓸 수 있어서 이 서버에서 나갑니다.\n"
                + "쓰고 싶으면 봇 주인에게 이 서버 ID 를 알려 주세요: `" + guild.getId() + "`";
    }
}
