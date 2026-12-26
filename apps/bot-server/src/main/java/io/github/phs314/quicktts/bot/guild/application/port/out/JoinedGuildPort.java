package io.github.phs314.quicktts.bot.guild.application.port.out;

import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.util.List;
import java.util.concurrent.CompletionStage;

/**
 * 봇이 들어가 있는 디스코드 서버를 보고, 거기서 나간다.
 */
public interface JoinedGuildPort {

    List<GuildId> joinedGuilds();

    /**
     * 허용 목록에 없어서 나간다는 안내를 그 디스코드 서버에 남길 수 있으면 남기고 나간다. 이미 없으면 아무것도 하지 않는다.
     * 디스코드의 답을 기다리지 않고 바로 돌아온다. 부른 자리에서 예외를 던지지 않고, 실패는 모두 결과로 알린다.
     *
     * @return 디스코드가 답하면 끝난다. 나갔으면 true, 봇이 그 디스코드 서버에 없었으면 false, 나가지 못했으면 예외
     */
    CompletionStage<Boolean> leaveWithNotice(GuildId guildId);
}
