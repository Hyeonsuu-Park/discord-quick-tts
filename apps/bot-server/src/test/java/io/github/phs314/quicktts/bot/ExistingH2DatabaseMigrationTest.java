package io.github.phs314.quicktts.bot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.phs314.quicktts.bot.guild.adapter.out.persistence.AllowedGuildPersistenceAdapter;
import io.github.phs314.quicktts.bot.guild.adapter.out.persistence.AllowlistSeedPersistenceAdapter;
import io.github.phs314.quicktts.bot.guild.domain.AllowedGuild;
import io.github.phs314.quicktts.bot.identity.adapter.out.persistence.DevicePersistenceAdapter;
import io.github.phs314.quicktts.bot.identity.adapter.out.persistence.PairingPersistenceAdapter;
import io.github.phs314.quicktts.bot.identity.domain.Device;
import io.github.phs314.quicktts.bot.identity.domain.Pairing;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceId;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceName;
import io.github.phs314.quicktts.bot.identity.domain.vo.DeviceTokenHash;
import io.github.phs314.quicktts.bot.settings.adapter.out.persistence.UserSettingsPersistenceAdapter;
import io.github.phs314.quicktts.bot.settings.domain.UserSettings;
import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import io.github.phs314.quicktts.bot.shared.domain.vo.VoiceId;
import io.github.phs314.quicktts.bot.support.TestDatabase;
import io.github.phs314.quicktts.bot.support.TestJpa;
import java.time.Clock;
import java.time.Instant;
import javax.sql.DataSource;
import org.flywaydb.core.api.FlywayException;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Flyway 를 넣기 전에는 서버가 켜질 때마다 schema.sql 을 돌렸다. 그렇게 만든 H2 파일 DB(개발용 data/, 예전 exe 의
 * ~/.discord-quick-tts/data/)를 지우지 않고 그대로 이어 쓰는지 본다. 이어 받을 때는 처음 한 번
 * {@code QUICKTTS_FLYWAY_BASELINE_ON_MIGRATE=true} 로 켠다. 기본값으로는 기록 없는 DB 에 붙지 않는다(ADR 0073).
 */
class ExistingH2DatabaseMigrationTest {

    private static final DiscordUserId OWNER = new DiscordUserId(123456789012345678L);
    private static final GuildId GUILD = new GuildId(987654321098765432L);

    @Test
    void 기본_설정으로는_마이그레이션_기록_없이_테이블이_있는_DB_에_붙지_않는다() {
        DataSource dataSource = TestDatabase.H2.emptyDataSource();
        JdbcClient jdbc = JdbcClient.create(dataSource);
        createTablesLikeOldSchemaSql(jdbc);

        assertThatThrownBy(() -> TestDatabase.migrate(dataSource))
                .isInstanceOf(FlywayException.class)
                .hasMessageContaining("baseline");
    }

    @Test
    void 허용_목록_전에_만든_DB_는_V1_을_건너뛰고_허용_목록_테이블을_더한다() {
        DataSource dataSource = TestDatabase.H2.emptyDataSource();
        JdbcClient jdbc = JdbcClient.create(dataSource);
        createTablesLikeOldSchemaSql(jdbc);
        insertDeviceAndVoice(jdbc);

        TestDatabase.migrate(dataSource, true);

        assertThat(historyType(jdbc, "1")).isEqualTo("BASELINE");
        assertThat(historyType(jdbc, "2")).isEqualTo("SQL");
        try (var context = repositories(dataSource)) {
            assertKeepsDeviceAndVoice(context);
            var allowlist = context.getBean(AllowedGuildPersistenceAdapter.class);
            allowlist.saveIfAbsent(AllowedGuild.allow(GUILD, Instant.parse("2026-10-11T00:00:00Z")));
            assertThat(allowlist.findAll()).extracting(AllowedGuild::guildId).containsExactly(GUILD);
            assertThat(context.getBean(AllowlistSeedPersistenceAdapter.class).isSeeded()).isFalse();
        }
    }

    @Test
    void 허용_목록_테이블까지_있던_DB_는_목록을_그대로_둔다() {
        DataSource dataSource = TestDatabase.H2.emptyDataSource();
        JdbcClient jdbc = JdbcClient.create(dataSource);
        createTablesLikeOldSchemaSql(jdbc);
        jdbc.sql("""
                create table allowed_guild (
                    guild_id   bigint    primary key,
                    allowed_at timestamp not null
                )""").update();
        jdbc.sql("insert into allowed_guild values (:guild, current_timestamp)")
                .param("guild", GUILD.value())
                .update();
        insertDeviceAndVoice(jdbc);

        TestDatabase.migrate(dataSource, true);

        try (var context = repositories(dataSource)) {
            assertKeepsDeviceAndVoice(context);
            assertThat(context.getBean(AllowedGuildPersistenceAdapter.class).findAll())
                    .extracting(AllowedGuild::guildId)
                    .containsExactly(GUILD);
            // 이미 목록이 있던 DB 는 채운 것으로 이어 받는다 (V7).
            assertThat(context.getBean(AllowlistSeedPersistenceAdapter.class).isSeeded()).isTrue();
        }
    }

    /** 서버와 같은 JPA 설정으로 저장소 어댑터를 띄운다. 엔티티가 옛 DB 의 테이블과도 맞는지 함께 확인된다. */
    private static AnnotationConfigApplicationContext repositories(DataSource dataSource) {
        return TestJpa.context(dataSource, SystemClock.class, DevicePersistenceAdapter.class,
                PairingPersistenceAdapter.class, UserSettingsPersistenceAdapter.class, AllowedGuildPersistenceAdapter.class,
                AllowlistSeedPersistenceAdapter.class);
    }

    @Configuration
    static class SystemClock {

        @Bean
        Clock clock() {
            return Clock.systemUTC();
        }
    }

    private static void insertDeviceAndVoice(JdbcClient jdbc) {
        jdbc.sql("insert into device (token_hash, discord_user_id, registered_at, id, name)"
                        + " values (:hash, :owner, current_timestamp, 'old-device-id', '현수-PC')")
                .param("hash", "a".repeat(64))
                .param("owner", OWNER.value())
                .update();
        jdbc.sql("insert into voice_preference values (:owner, 'edge:ko-KR-SunHiNeural')")
                .param("owner", OWNER.value())
                .update();
    }

    private static void assertKeepsDeviceAndVoice(AnnotationConfigApplicationContext context) {
        var devices = context.getBean(DevicePersistenceAdapter.class);
        assertThat(devices.findByUserId(OWNER))
                .singleElement()
                .satisfies(device -> assertThat(device.id().value()).isEqualTo("old-device-id"));
        assertThat(devices.findByTokenHash(new DeviceTokenHash("a".repeat(64))))
                .hasValueSatisfying(device -> assertThat(device.id().value()).isEqualTo("old-device-id"));
        Device added = Device.restore(DeviceId.generate(), new DeviceTokenHash("b".repeat(64)), OWNER,
                new DeviceName("노트북"), Instant.parse("2026-11-01T00:00:00Z"), null);
        devices.save(added);
        assertThat(devices.findById(added.id())).isPresent();
        var pairings = context.getBean(PairingPersistenceAdapter.class);
        Pairing pairing = Pairing.issue(OWNER, Instant.now());
        pairings.save(pairing);
        assertThat(pairings.findAndDelete(pairing.code())).isPresent();
        var settings = context.getBean(UserSettingsPersistenceAdapter.class);
        assertThat(settings.find(OWNER).flatMap(UserSettings::voiceId)).contains(new VoiceId("edge:ko-KR-SunHiNeural"));
        settings.save(new UserSettings(OWNER, new VoiceId("edge:ko-KR-InJoonNeural")));
        assertThat(settings.find(OWNER).flatMap(UserSettings::voiceId)).contains(new VoiceId("edge:ko-KR-InJoonNeural"));
    }

    private static String historyType(JdbcClient jdbc, String version) {
        return jdbc.sql("select \"type\" from \"flyway_schema_history\" where \"version\" = :version")
                .param("version", version)
                .query(String.class)
                .single();
    }

    /** 허용 목록이 생기기 전, 지워진 schema.sql 을 마지막으로 돌린 뒤의 모양. */
    private static void createTablesLikeOldSchemaSql(JdbcClient jdbc) {
        jdbc.sql("""
                create table device (
                    token_hash      varchar(64) primary key,
                    discord_user_id bigint      not null,
                    registered_at   timestamp   not null
                )""").update();
        jdbc.sql("alter table device add column id varchar(36)").update();
        jdbc.sql("alter table device add column name varchar(50)").update();
        jdbc.sql("create unique index ux_device_id on device (id)").update();
        jdbc.sql("create index idx_device_discord_user_id on device (discord_user_id)").update();
        jdbc.sql("""
                create table voice_preference (
                    discord_user_id bigint       primary key,
                    voice_id        varchar(100) not null
                )""").update();
    }
}
