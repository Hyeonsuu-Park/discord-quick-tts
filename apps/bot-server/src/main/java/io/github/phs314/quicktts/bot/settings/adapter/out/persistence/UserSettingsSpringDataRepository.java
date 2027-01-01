package io.github.phs314.quicktts.bot.settings.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface UserSettingsSpringDataRepository extends JpaRepository<UserSettingsJpaEntity, Long> {
}
