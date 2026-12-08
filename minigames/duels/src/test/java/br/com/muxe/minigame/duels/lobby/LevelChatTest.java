package br.com.muxe.minigame.duels.lobby;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.bukkit.stats.LevelBadges;
import br.com.muxe.minigame.duels.DuelsPlugin;
import br.com.muxe.minigame.duels.stats.domain.DuelCounters;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LevelChatTest {

    private static final LevelBadges BADGES = LevelBadges.from(LocalizedConfig.bundled(DuelsPlugin.class, "config.yml").standard().getConfigurationSection("levels"));
    private static final List<String> FAMILIES = List.of("the_bridge", "sumo", "bed_fight");
    private static final DuelStats STATS = new DuelStats(Map.of("sumo", xp(8_500), "bed_fight", xp(16_000)), Map.of());

    @Test
    void theChosenFamilyIsTheOneInTheChat() {
        assertThat(LevelChat.family("sumo", STATS, FAMILIES)).contains("sumo");
        assertThat(LevelChat.badge(BADGES, "sumo", STATS, FAMILIES)).isEqualTo("&a[13&l✶&a]");
    }

    @Test
    void withoutAChoiceTheChatShowsTheHighestLevel() {
        assertThat(LevelChat.family("", STATS, FAMILIES)).contains("bed_fight");
        assertThat(LevelChat.badge(BADGES, "", STATS, FAMILIES)).isEqualTo("&b[20&l✽&b]");
    }

    @Test
    void aNewPlayerShowsLevelZero() {
        assertThat(LevelChat.family("", DuelStats.EMPTY, FAMILIES)).isEmpty();
        assertThat(LevelChat.badge(BADGES, "removida", DuelStats.EMPTY, FAMILIES)).isEqualTo("&7[0&l✫&7]");
    }

    private static DuelCounters xp(long xp) {
        return new DuelCounters(0, 0, 0, 0, 0, 0, 0, 0, xp);
    }
}
