package io.github.phs314.quicktts.bot.guild.adapter.out.persistence;

import io.github.phs314.quicktts.bot.guild.application.port.out.AllowlistSeedPort;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 허용 목록을 처음 채웠는지를 {@code allowlist_seed} 테이블에 저장한다. 스키마는 {@code db/migration} 에 있다.
 */
@Component
@RequiredArgsConstructor
public class AllowlistSeedPersistenceAdapter implements AllowlistSeedPort {

    private final AllowlistSeedSpringDataRepository allowlistSeedSpringDataRepository;

    @Override
    public boolean isSeeded() {
        return allowlistSeedSpringDataRepository.existsById(AllowlistSeedJpaEntity.ONLY_ID);
    }

    @Override
    public void markSeeded(Instant seededAt) {
        if (!isSeeded()) {
            allowlistSeedSpringDataRepository.save(new AllowlistSeedJpaEntity(seededAt));
        }
    }
}
