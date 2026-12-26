package io.github.phs314.quicktts.bot.guild.application.port.out;

import java.time.Instant;

/** 허용 목록을 처음 채웠는지를 메모리에 두는 대역. 처음에는 채우지 않은 상태다. */
public class FakeAllowlistSeedPort implements AllowlistSeedPort {

    private Instant seededAt;

    @Override
    public boolean isSeeded() {
        return seededAt != null;
    }

    @Override
    public void markSeeded(Instant seededAt) {
        if (this.seededAt == null) {
            this.seededAt = seededAt;
        }
    }
}
