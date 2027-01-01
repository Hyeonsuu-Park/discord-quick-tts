package io.github.phs314.quicktts.bot.guild.adapter.out.persistence;

import io.github.phs314.quicktts.bot.guild.application.port.out.AllowlistSeedPort;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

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
