package io.github.phs314.quicktts.bot.guild.application.service;

import io.github.phs314.quicktts.bot.guild.application.port.in.GetAllowlistUseCase;
import io.github.phs314.quicktts.bot.guild.application.port.in.dto.AllowedGuildDto;
import io.github.phs314.quicktts.bot.guild.application.port.in.dto.GuildAllowlistDto;
import io.github.phs314.quicktts.bot.guild.application.port.in.query.GetAllowlistQuery;
import io.github.phs314.quicktts.bot.guild.application.port.out.AllowedGuildPort;
import io.github.phs314.quicktts.bot.guild.application.port.out.GuildAllowlistConfigPort;
import io.github.phs314.quicktts.bot.guild.application.support.BotOwnerAuthorizer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetAllowlistService implements GetAllowlistUseCase {

    private final BotOwnerAuthorizer botOwnerAuthorizer;
    private final AllowedGuildPort allowedGuildPort;
    private final GuildAllowlistConfigPort guildAllowlistConfigPort;

    @Override
    public GuildAllowlistDto getAllowlist(GetAllowlistQuery query) {
        botOwnerAuthorizer.authorize(query.requester(), "list");
        return new GuildAllowlistDto(guildAllowlistConfigPort.isEnabled(),
                allowedGuildPort.findAll().stream().map(AllowedGuildDto::from).toList());
    }
}
