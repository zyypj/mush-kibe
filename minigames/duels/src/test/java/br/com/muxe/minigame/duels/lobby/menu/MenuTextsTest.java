package br.com.muxe.minigame.duels.lobby.menu;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.bukkit.stats.LevelBadges;
import br.com.muxe.core.common.stats.domain.DuelsLevels;
import br.com.muxe.minigame.duels.DuelsPlugin;
import br.com.muxe.minigame.duels.stats.domain.DuelCounters;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MenuTextsTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");
    private static final LevelBadges BADGES = LevelBadges.from(TEXTS.standard().getConfigurationSection("levels"));
    private static final List<String> ORDER = List.of("uhc", "the_bridge", "sumo", "bed_fight", "boxing");
    private static final DuelStats STATS = new DuelStats(Map.of("the_bridge", xp(17_132), "bed_fight", xp(8_689), "uhc", xp(2_333), "sumo", xp(1_390)), Map.of());

    @Test
    void theProgressBarFillsTwelvePiecesRoundingDownAsInTheReference() {
        assertThat(MenuTexts.bar(new DuelsLevels.Progress(20, 1132, 1500))).isEqualTo("&a▮▮▮▮▮▮▮▮▮&7▮▮▮");
        assertThat(MenuTexts.bar(new DuelsLevels.Progress(13, 189, 1000))).isEqualTo("&a▮▮&7▮▮▮▮▮▮▮▮▮▮");
        assertThat(MenuTexts.bar(new DuelsLevels.Progress(4, 333, 500))).isEqualTo("&a▮▮▮▮▮▮▮&7▮▮▮▮▮");
        assertThat(MenuTexts.bar(new DuelsLevels.Progress(1, 36, 500))).isEqualTo("&7▮▮▮▮▮▮▮▮▮▮▮▮");
        assertThat(MenuTexts.bar(new DuelsLevels.Progress(1, 500, 500))).isEqualTo("&a▮▮▮▮▮▮▮▮▮▮▮▮");
    }

    @Test
    void theLevelLoreShowsTheBadgeAndTheProgressIntoTheLevel() {
        List<String> lore = MenuTexts.levelLore(List.of("&7Nível: {level}", " &f[{bar}&f] &7({into}/{needed})"), 17_132, BADGES::of);

        assertThat(lore).containsExactly("&7Nível: &b[20&l✽&b]", " &f[&a▮▮▮▮▮▮▮▮▮&7▮▮▮&f] &7(1132/1500)");
    }

    @Test
    void familiesAreRankedByXpAndTiesKeepTheConfiguredOrder() {
        assertThat(MenuTexts.ranked(STATS, ORDER)).containsExactly("the_bridge", "bed_fight", "uhc", "sumo", "boxing");
        assertThat(MenuTexts.ranked(DuelStats.EMPTY, ORDER)).containsExactlyElementsOf(ORDER);
    }

    @Test
    void theLevelsButtonListsTheThreeStrongestFamilies() {
        List<String> top = MenuTexts.top(List.of("&a1º {family}: {level}", "&e2º {family}: {level}", "&c3º {family}: {level}"), STATS, ORDER,
            family -> family.toUpperCase(), BADGES::of);

        assertThat(top).containsExactly("&a1º THE_BRIDGE: &b[20&l✽&b]", "&e2º BED_FIGHT: &a[13&l✶&a]", "&c3º UHC: &7[4&l✫&7]");
    }

    @Test
    void thePingLoreMarksTheSelectedRange() {
        DuelsMenuSettings.Ping ping = DuelsMenuSettings.from(TEXTS.standard().getConfigurationSection("lobby")).preferences().ping();

        assertThat(MenuTexts.pingRanges(ping, 0)).containsExactly("&7- &a±50 ms", "&7- &2±100 ms", "&7- &e±150 ms", "&7- &c±200 ms",
            "&a- &7Desligado&7 (Selecionado)");
        assertThat(MenuTexts.pingRanges(ping, 100).get(1)).isEqualTo("&a- &2±100 ms&7 (Selecionado)");
    }

    @Test
    void expandingAPlaceholderLineInsertsEveryReplacementLine() {
        assertThat(MenuTexts.expand(List.of(" ", "{top}", " "), "{top}", List.of("a", "b"))).containsExactly(" ", "a", "b", " ");
    }

    private static DuelCounters xp(long xp) {
        return new DuelCounters(0, 0, 0, 0, 0, 0, 0, 0, xp);
    }
}
