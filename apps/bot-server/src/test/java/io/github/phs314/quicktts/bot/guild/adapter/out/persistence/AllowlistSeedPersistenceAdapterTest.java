package io.github.phs314.quicktts.bot.guild.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.phs314.quicktts.bot.support.TestDatabase;
import io.github.phs314.quicktts.bot.support.TestJpa;
import java.time.Instant;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.Parameter;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.jdbc.core.simple.JdbcClient;

@ParameterizedClass
@EnumSource(TestDatabase.class)
class AllowlistSeedPersistenceAdapterTest {

    private static final Instant FIRST = Instant.parse("2026-12-26T00:00:00Z");
    private static final Instant LATER = Instant.parse("2026-12-27T00:00:00Z");

    @Parameter
    TestDatabase database;

    @Test
    void 처음에는_채우지_않은_상태이고_적으면_채운_상태다() {
        DataSource dataSource = database.dataSource();
        try (var context = TestJpa.context(dataSource, AllowlistSeedPersistenceAdapter.class)) {
            var seed = context.getBean(AllowlistSeedPersistenceAdapter.class);
            assertThat(seed.isSeeded()).isFalse();

            seed.markSeeded(FIRST);

            assertThat(seed.isSeeded()).isTrue();
        }
    }

    @Test
    void 다시_적어도_처음_채운_시각이_남는다() {
        DataSource dataSource = database.dataSource();
        try (var context = TestJpa.context(dataSource, AllowlistSeedPersistenceAdapter.class)) {
            var seed = context.getBean(AllowlistSeedPersistenceAdapter.class);
            seed.markSeeded(FIRST);
            seed.markSeeded(LATER);

            assertThat(context.getBean(AllowlistSeedSpringDataRepository.class).findAll()).hasSize(1);
            assertThat(JdbcClient.create(dataSource)
                    .sql("select count(*) from allowlist_seed where seeded_at < :later")
                    .param("later", java.sql.Timestamp.from(LATER))
                    .query(Integer.class).single()).isEqualTo(1);
        }
    }
}
