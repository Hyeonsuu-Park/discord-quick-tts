package io.github.phs314.quicktts.bot.guild.application.port.out;

import java.time.Instant;

/**
 * 허용 목록을 처음 채웠는지 기억한다. 목록이 비어 있는 것만으로는 처음 켠 것인지, 봇 주인이 모두 뺀 것인지 알 수 없다 (ADR 0083).
 */
public interface AllowlistSeedPort {

    boolean isSeeded();

    /** 채웠다고 적는다. 이미 적혀 있으면 아무것도 하지 않는다. */
    void markSeeded(Instant seededAt);
}
