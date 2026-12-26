package io.github.phs314.quicktts.bot.guild.adapter.in.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;

class GuildReconciliationSchedulerTest {

    @Test
    void 부를_때마다_모든_서버를_허용_목록에_맞춘다() {
        AtomicInteger reconciled = new AtomicInteger();
        GuildReconciliationScheduler scheduler = new GuildReconciliationScheduler(reconciled::incrementAndGet);

        scheduler.reconcile();
        scheduler.reconcile();

        assertThat(reconciled).hasValue(2);
    }

    @Test
    void 켜질_때의_허용_목록_채우기와_겹치지_않게_첫_번째도_기다린다() throws NoSuchMethodException {
        Scheduled scheduled = GuildReconciliationScheduler.class.getDeclaredMethod("reconcile")
                .getAnnotation(Scheduled.class);

        assertThat(scheduled.initialDelay()).isPositive();
        assertThat(scheduled.fixedDelay()).isPositive();
    }
}
