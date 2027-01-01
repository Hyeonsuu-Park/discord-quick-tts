package io.github.phs314.quicktts.bot.guild.domain.vo;

import io.github.phs314.quicktts.bot.shared.domain.vo.GuildId;
import java.util.List;
import java.util.Set;

/**
 * 봇이 어느 디스코드 서버에 머물러도 되는지는 여기서만 정한다.
 *
 * @param enabled 쓰지 않으면 어느 디스코드 서버에나 머문다
 */
public record GuildAllowlist(boolean enabled, Set<GuildId> guilds) {

    public GuildAllowlist {
        guilds = Set.copyOf(guilds);
    }

    public boolean allows(GuildId guildId) {
        return !enabled || guilds.contains(guildId);
    }

    public List<GuildId> notAllowed(List<GuildId> joined) {
        return joined.stream().filter(guildId -> !allows(guildId)).toList();
    }

    /**
     * 채운 적 없이 비어 있으면 봇이 이미 쓰이던 디스코드 서버에서 쫓겨나지 않게 처음 채운다.
     * 채운 적이 있는데 비어 있으면 봇 주인이 모두 뺀 것이라 채우지 않는다.
     */
    public boolean needsSeeding(boolean seededBefore) {
        return enabled && !seededBefore && guilds.isEmpty();
    }
}
