package io.github.phs314.quicktts.bot.guild.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * {@link AllowlistSeedJpaEntity} 를 읽고 쓰는 Spring Data 저장소. {@link AllowlistSeedPersistenceAdapter} 만 쓴다.
 */
interface AllowlistSeedSpringDataRepository extends JpaRepository<AllowlistSeedJpaEntity, Integer> {
}
