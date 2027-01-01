package io.github.phs314.quicktts.bot.guild.adapter.out.event;

import io.github.phs314.quicktts.bot.guild.application.port.out.GuildAllowlistEventPort;
import io.github.phs314.quicktts.bot.guild.domain.event.GuildRemovedFromAllowlist;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GuildAllowlistEventAdapter implements GuildAllowlistEventPort {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(GuildRemovedFromAllowlist event) {
        applicationEventPublisher.publishEvent(event);
    }
}
