package io.github.phs314.quicktts.bot.guild.adapter.out.discord;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.util.concurrent.CompletableFuture;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.entities.channel.unions.DefaultGuildChannelUnion;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;
import net.dv8tion.jda.api.requests.ErrorResponse;
import net.dv8tion.jda.api.requests.restaction.MessageCreateAction;
import net.dv8tion.jda.api.sharding.ShardManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class JoinedGuildDiscordAdapterTest {

    private static final GuildId GUILD_ID = new GuildId(100L);

    private final ShardManager shardManager = mock(ShardManager.class);
    private final Guild guild = mock(Guild.class, RETURNS_DEEP_STUBS);
    /** 나가기 요청에 디스코드가 줄 답 */
    private final CompletableFuture<Void> leaveAnswer = new CompletableFuture<>();
    private final JoinedGuildDiscordAdapter joinedGuild = new JoinedGuildDiscordAdapter(shardManager);

    @BeforeEach
    void setUp() {
        when(shardManager.getGuildById(GUILD_ID.value())).thenReturn(guild);
        when(guild.getId()).thenReturn("100");
        when(guild.getSystemChannel()).thenReturn(null);
        when(guild.getDefaultChannel()).thenReturn(null);
        when(guild.leave().submit()).thenReturn(leaveAnswer);
        clearInvocations(guild);
    }

    @Test
    void 시스템_채널에_안내를_남긴_뒤에_나간다() {
        TextChannel system = channel(true);
        when(guild.getSystemChannel()).thenReturn(system);
        CompletableFuture<Message> noticeAnswer = noticeAnswerOf(system);

        joinedGuild.leaveWithNotice(GUILD_ID);

        ArgumentCaptor<String> notice = ArgumentCaptor.forClass(String.class);
        verify(system).sendMessage(notice.capture());
        assertThat(notice.getValue()).contains("`100`");
        verify(guild, never()).leave();

        noticeAnswer.complete(mock(Message.class));
        verify(guild).leave();
    }

    @Test
    void 안내를_남기지_못해도_나간다() {
        TextChannel system = channel(true);
        when(guild.getSystemChannel()).thenReturn(system);
        CompletableFuture<Message> noticeAnswer = noticeAnswerOf(system);

        joinedGuild.leaveWithNotice(GUILD_ID);

        noticeAnswer.completeExceptionally(new RuntimeException("권한 없음"));
        verify(guild).leave();
    }

    @Test
    void 시스템_채널에_쓸_수_없으면_기본_채널에_남긴다() {
        TextChannel system = channel(false);
        when(guild.getSystemChannel()).thenReturn(system);
        DefaultGuildChannelUnion fallback = mock(DefaultGuildChannelUnion.class,
                withSettings().extraInterfaces(GuildMessageChannel.class).defaultAnswer(RETURNS_DEEP_STUBS));
        when(((GuildMessageChannel) fallback).canTalk()).thenReturn(true);
        noticeAnswerOf((GuildMessageChannel) fallback);
        when(guild.getDefaultChannel()).thenReturn(fallback);

        joinedGuild.leaveWithNotice(GUILD_ID);

        verify(system, never()).sendMessage(anyString());
        verify((GuildMessageChannel) fallback).sendMessage(anyString());
    }

    @Test
    void 글을_쓸_채널이_없으면_안내_없이_나간다() {
        joinedGuild.leaveWithNotice(GUILD_ID);

        verify(guild).leave();
    }

    @Test
    void 디스코드가_답하면_나간_것이다() {
        CompletableFuture<Boolean> left = joinedGuild.leaveWithNotice(GUILD_ID).toCompletableFuture();
        assertThat(left).isNotDone();

        leaveAnswer.complete(null);

        assertThat(left).isCompletedWithValue(true);
    }

    @Test
    void 디스코드가_거절하면_실패로_끝난다() {
        CompletableFuture<Boolean> left = joinedGuild.leaveWithNotice(GUILD_ID).toCompletableFuture();

        leaveAnswer.completeExceptionally(new RuntimeException("디스코드 오류"));

        assertThat(left).isCompletedExceptionally();
    }

    @Test
    void 부른_자리에서_예외가_나도_결과로_알린다() {
        when(guild.leave()).thenThrow(new IllegalStateException("봇이 주인인 서버"));

        assertThat(joinedGuild.leaveWithNotice(GUILD_ID).toCompletableFuture()).isCompletedExceptionally();
    }

    @Test
    void 디스코드가_모르는_서버라고_하면_이미_나간_것이다() {
        ErrorResponseException unknownGuild = mock(ErrorResponseException.class);
        when(unknownGuild.getErrorResponse()).thenReturn(ErrorResponse.UNKNOWN_GUILD);
        CompletableFuture<Boolean> left = joinedGuild.leaveWithNotice(GUILD_ID).toCompletableFuture();

        leaveAnswer.completeExceptionally(unknownGuild);

        assertThat(left).isCompletedWithValue(false);
    }

    @Test
    void 나가지_못해_다시_시도해도_안내는_한_번만_남긴다() {
        TextChannel system = channel(true);
        when(guild.getSystemChannel()).thenReturn(system);
        noticeAnswerOf(system).complete(mock(Message.class));
        leaveAnswer.completeExceptionally(new RuntimeException("디스코드 오류"));

        joinedGuild.leaveWithNotice(GUILD_ID);
        joinedGuild.leaveWithNotice(GUILD_ID);

        verify(system, times(1)).sendMessage(anyString());
        verify(guild, times(2)).leave();
    }

    @Test
    void 나간_뒤_다시_초대됐다가_나가면_안내를_다시_남긴다() {
        TextChannel system = channel(true);
        when(guild.getSystemChannel()).thenReturn(system);
        noticeAnswerOf(system).complete(mock(Message.class));
        leaveAnswer.complete(null);

        joinedGuild.leaveWithNotice(GUILD_ID);
        joinedGuild.leaveWithNotice(GUILD_ID);

        verify(system, times(2)).sendMessage(anyString());
    }

    @Test
    void 이미_나간_서버면_아무것도_하지_않는다() {
        when(shardManager.getGuildById(GUILD_ID.value())).thenReturn(null);

        assertThat(joinedGuild.leaveWithNotice(GUILD_ID).toCompletableFuture()).isCompletedWithValue(false);

        verify(guild, never()).leave();
    }

    private static TextChannel channel(boolean canTalk) {
        TextChannel channel = mock(TextChannel.class, RETURNS_DEEP_STUBS);
        when(channel.canTalk()).thenReturn(canTalk);
        return channel;
    }

    /** 안내 메시지 보내기에 디스코드가 줄 답 */
    private static CompletableFuture<Message> noticeAnswerOf(GuildMessageChannel channel) {
        CompletableFuture<Message> answer = new CompletableFuture<>();
        MessageCreateAction send = mock(MessageCreateAction.class);
        when(send.submit()).thenReturn(answer);
        when(channel.sendMessage(anyString())).thenReturn(send);
        return answer;
    }
}
