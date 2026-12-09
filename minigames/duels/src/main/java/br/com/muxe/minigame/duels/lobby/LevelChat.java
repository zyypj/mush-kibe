package br.com.muxe.minigame.duels.lobby;

import br.com.muxe.core.bukkit.stats.LevelBadges;
import br.com.muxe.core.bukkit.text.Colors;
import br.com.muxe.core.common.stats.domain.DuelsLevels;
import br.com.muxe.minigame.duels.profile.PlayerProfiles;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public final class LevelChat implements Listener {

    private final DuelStatsCache stats;
    private final PlayerProfiles profiles;
    private final LevelBadges badges;
    private final List<String> families;

    public LevelChat(DuelStatsCache stats, PlayerProfiles profiles, LevelBadges badges, List<String> families) {
        this.stats = stats;
        this.profiles = profiles;
        this.badges = badges;
        this.families = List.copyOf(families);
    }

    public static Optional<String> family(String chosen, DuelStats stats, List<String> families) {
        if (families.contains(chosen)) {
            return Optional.of(chosen);
        }
        return families.stream()
            .filter(family -> stats.family(family).xp() > 0)
            .max(Comparator.comparingLong((String family) -> stats.family(family).xp()).thenComparing(family -> -families.indexOf(family)));
    }

    public static String badge(LevelBadges badges, String chosen, DuelStats stats, List<String> families) {
        long xp = family(chosen, stats, families).map(family -> stats.family(family).xp()).orElse(0L);
        return badges.of(DuelsLevels.of(xp).level());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        UUID player = event.getPlayer().getUniqueId();
        String badge = badge(badges, profiles.preferences(player).chatFamily(), stats.of(player), families);
        event.setFormat(Colors.translate(badge) + " " + event.getFormat());
    }
}
