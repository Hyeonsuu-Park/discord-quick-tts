package io.github.phs314.quicktts.bot.guild.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface AllowlistSeedSpringDataRepository extends JpaRepository<AllowlistSeedJpaEntity, Integer> {
}
