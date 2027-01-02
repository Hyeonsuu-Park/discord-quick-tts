package io.github.phs314.quicktts.bot.speech.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface UserSettingsSpringDataRepository extends JpaRepository<UserSettingsJpaEntity, Long> {
}
