package io.github.phs314.quicktts.bot.identity.adapter.out.persistence;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

interface DeviceSpringDataRepository extends JpaRepository<DeviceJpaEntity, String> {

    Optional<DeviceJpaEntity> findByTokenHash(String tokenHash);

    List<DeviceJpaEntity> findByDiscordUserIdOrderByRegisteredAt(long discordUserId);

    /** 한 문장으로 고쳐서 엔티티를 먼저 읽지 않는다. */
    @Transactional
    @Modifying
    @Query("update DeviceJpaEntity d set d.lastUsedAt = :usedAt where d.id = :id")
    int updateLastUsedAt(String id, Instant usedAt);

    /** 한 문장으로 지워서 엔티티를 먼저 읽지 않는다. */
    @Transactional
    @Modifying
    @Query("delete from DeviceJpaEntity d where d.id = :id")
    int deleteDeviceById(String id);

    @Transactional
    @Modifying
    @Query("delete from DeviceJpaEntity d where d.discordUserId = :discordUserId")
    int deleteByDiscordUserId(long discordUserId);
}
