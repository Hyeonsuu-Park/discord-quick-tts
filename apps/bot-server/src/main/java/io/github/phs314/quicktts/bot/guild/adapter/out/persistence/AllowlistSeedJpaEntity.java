package io.github.phs314.quicktts.bot.guild.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * {@code allowlist_seed} 테이블의 한 줄. 허용 목록은 하나뿐이라 줄도 {@link #ONLY_ID} 하나뿐이다.
 */
@Entity
@Table(name = "allowlist_seed")
class AllowlistSeedJpaEntity {

    static final int ONLY_ID = 1;

    @Id
    @Column(name = "id")
    private int id;

    @Column(name = "seeded_at")
    private Instant seededAt;

    protected AllowlistSeedJpaEntity() {
    }

    AllowlistSeedJpaEntity(Instant seededAt) {
        this.id = ONLY_ID;
        this.seededAt = seededAt;
    }
}
