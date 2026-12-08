package br.com.muxe.minigame.duels.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.minigame.duels.DuelsPlugin;
import java.util.List;
import java.util.SplittableRandom;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

class DuelSettingsTest {

    private final ConfigurationSection config = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml").standard();

    @Test
    void theBundledXpRewardsPayForWinsKillsGoalsAndBeds() {
        XpRewards xp = DuelSettings.from(config).xp();

        assertThat(xp.of(false, 0, 0, 0)).isEqualTo(5);
        assertThat(xp.of(true, 2, 3, 1)).isEqualTo(5 + 30 + 2 * 3 + 3 * 10 + 10);
        assertThat(XpRewards.from(null)).isEqualTo(XpRewards.NONE);
    }

    @Test
    void skyWarsChestsDrawBetweenTheMinimumAndMaximumRolls() {
        SkyWarsLoot loot = DuelSettings.from(config).loot();

        for (int seed = 0; seed < 50; seed++) {
            List<SkyWarsLoot.Pick> picks = loot.picks(new SplittableRandom(seed));
            assertThat(picks).hasSizeBetween(4, 7);
            assertThat(picks).allSatisfy(pick -> assertThat(pick.amount()).isBetween(pick.entry().minAmount(), pick.entry().maxAmount()));
        }
        assertThat(loot.entries()).extracting(entry -> entry.item().material()).contains(Material.STONE_SWORD, Material.GOLDEN_APPLE);
    }

    @Test
    void anEmptyLootTableDrawsNothing() {
        assertThat(SkyWarsLoot.EMPTY.picks(new SplittableRandom(1))).isEmpty();
        assertThatThrownBy(() -> new SkyWarsLoot(3, 2, List.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void everyStyleHasAScoreboardObjective() {
        Objectives objectives = Objectives.from(config.getConfigurationSection("scoreboard.objectives"));

        assertThat(objectives.bridge()).contains("{goals}", "{target}");
        assertThat(objectives.boxing()).contains("{hits}", "{target}");
        assertThat(objectives.lives()).contains("{lives}");
        assertThat(objectives.bedAlive()).isNotBlank();
        assertThat(objectives.bedBroken()).isNotBlank();
    }
}
