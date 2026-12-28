package br.com.muxe.minigame.duels.mode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.minigame.api.settings.KnockbackChoice;
import br.com.muxe.minigame.duels.DuelsPlugin;
import br.com.muxe.minigame.duels.mode.DuelModes.DuelMode;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.junit.jupiter.api.Test;

class DuelModesTest {

    private static final Set<String> EMPTY_KITS = Set.of("sumo", "sky_wars");

    private final ConfigurationSection config = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml").standard();
    private final DuelModes modes = DuelModes.from(config);

    @Test
    void everyBundledModeHasAFamilyAKitAndAKnockbackProfile() {
        Set<String> kits = config.getConfigurationSection("kits").getKeys(false);
        KnockbackChoice knockback = KnockbackChoice.from(config.getConfigurationSection("knockback"));

        assertThat(modes.modes()).hasSize(33);
        for (DuelMode mode : modes.modes()) {
            assertThat(modes.family(mode.family())).as(mode.id()).isPresent();
            assertThat(kits.contains(mode.kit()) || EMPTY_KITS.contains(mode.kit())).as(mode.id()).isTrue();
            assertThat(knockback.modes()).as(mode.id()).containsKey(mode.id());
        }
    }

    @Test
    void sopaAndHgSimulatorAreNotPlayedHere() {
        assertThat(modes.mode("sopa")).isEmpty();
        assertThat(modes.mode("hg_simulator")).isEmpty();
    }

    @Test
    void theBridgeScoresGoalsRespawnsAtOnceAndHealsOnlyWithGoldenApples() {
        FamilyRules bridge = modes.rules("the_bridge_2v2");

        assertThat(bridge.style()).isEqualTo(DuelStyle.BRIDGE);
        assertThat(bridge.goals()).isEqualTo(5);
        assertThat(bridge.respawnSeconds()).isZero();
        assertThat(bridge.respawns()).isTrue();
        assertThat(bridge.arrowRegenTicks()).isEqualTo(70);
        assertThat(bridge.naturalRegen()).isFalse();
        assertThat(bridge.fallDamage()).isFalse();
        assertThat(bridge.instantGoldenApple()).isTrue();
        assertThat(bridge.goalProtection()).isEqualTo(5);
        assertThat(bridge.spawnProtection()).isEqualTo(3);
        assertThat(modes.rules("sumo").goalProtection()).isZero();
        assertThat(modes.rules("sumo").fallDamage()).isTrue();
        assertThat(modes.rules("sumo").instantGoldenApple()).isFalse();
        assertThat(bridge.cageSeconds()).isEqualTo(5);
        assertThat(bridge.scoreOrder()).containsExactly("vermelho", "azul", "verde", "amarelo");
        assertThat(modes.modesWith(DuelStyle.BRIDGE)).containsExactly("the_bridge", "the_bridge_2v2", "the_bridge_3v3", "the_bridge_4v4", "the_bridge_1v1v1v1");
    }

    @Test
    void boxingCountsHitsAndDealsNoDamage() {
        FamilyRules boxing = modes.rules("boxing");

        assertThat(boxing.damage()).isFalse();
        assertThat(boxing.hits()).isEqualTo(100);
        assertThat(boxing.effects()).containsExactly(new FamilyRules.Effect("SPEED", 1));
    }

    @Test
    void pearlFightShowsItsThreeLivesAsHealthAndTakesPlacedBlocksBackAfterTenSeconds() {
        FamilyRules pearl = modes.rules("pearl_fight");
        FamilyRules classic = modes.rules("classic");

        assertThat(pearl.style()).isEqualTo(DuelStyle.LIVES);
        assertThat(pearl.lives()).isEqualTo(3);
        assertThat(pearl.livesAsHealth()).isTrue();
        assertThat(pearl.blockReturnTicks()).isEqualTo(200);
        assertThat(pearl.respawnSeconds()).isEqualTo(3);
        assertThat(pearl.respawnProtectionSeconds()).isEqualTo(3);
        assertThat(pearl.announceEliminations()).isFalse();
        assertThat(pearl.damage()).isFalse();
        assertThat(pearl.fallDamage()).isFalse();
        assertThat(pearl.naturalRegen()).isFalse();
        assertThat(pearl.scoreOrder()).containsExactly("vermelho", "azul");
        assertThat(pearl.livesBelowName()).isFalse();
        assertThat(pearl.tnt()).isFalse();
        assertThat(pearl.blockArena()).isEqualTo(BlockArenaRules.NONE);
        assertThat(classic.livesAsHealth()).isFalse();
        assertThat(classic.blockReturnTicks()).isZero();
        assertThat(classic.announceEliminations()).isTrue();
        assertThat(classic.respawnProtectionSeconds()).isEqualTo(FamilyRules.STANDARD_PROTECTION);
    }

    @Test
    void blockSumoIsAFreeForAllOfEightWithFiveLivesAndItemsInTheArena() {
        FamilyRules sumo = modes.rules("block_sumo");
        ConfigurationSection mode = config.getConfigurationSection("modes.block_sumo");
        List<TeamColor> teams = mode.getStringList("fixed-teams").stream().map(TeamColor::find).map(Optional::orElseThrow).toList();

        assertThat(mode.getInt("min-players")).isEqualTo(2);
        assertThat(mode.getInt("max-players")).isEqualTo(8);
        assertThat(mode.getInt("team-size")).isEqualTo(1);
        assertThat(teams).hasSize(8).doesNotHaveDuplicates();
        assertThat(sumo.style()).isEqualTo(DuelStyle.LIVES);
        assertThat(sumo.lives()).isEqualTo(5);
        assertThat(sumo.livesAsHealth()).isTrue();
        assertThat(sumo.livesBelowName()).isTrue();
        assertThat(sumo.hideLostLives()).isTrue();
        assertThat(sumo.damage()).isFalse();
        assertThat(sumo.fallDamage()).isFalse();
        assertThat(sumo.naturalRegen()).isFalse();
        assertThat(sumo.fireballs()).isTrue();
        assertThat(sumo.tnt()).isTrue();
        assertThat(sumo.respawnSeconds()).isEqualTo(3);
        assertThat(sumo.timeLimitSeconds()).isEqualTo(900);
        assertThat(sumo.announceEliminations()).isFalse();
        assertThat(sumo.scoreOrder()).containsExactlyInAnyOrderElementsOf(mode.getStringList("fixed-teams"));
        assertThat(sumo.blockArena()).isEqualTo(new BlockArenaRules(true, 100, 10, 200, 30, 30, 60));
    }

    @Test
    void blockFightCountsFiftyPointsLosingOnePerHitAndTenPerFall() {
        FamilyRules block = modes.rules("block_fight");

        assertThat(block.style()).isEqualTo(DuelStyle.POINTS);
        assertThat(block.points()).isEqualTo(new FamilyRules.Points(50, 1, 10));
        assertThat(modes.rules("block_fight_2v2")).isEqualTo(block);
        assertThat(block.respawns()).isTrue();
        assertThat(block.respawnSeconds()).isEqualTo(3);
        assertThat(block.respawnProtectionSeconds()).isEqualTo(3);
        assertThat(block.announceEliminations()).isFalse();
        assertThat(block.build()).isTrue();
        assertThat(block.damage()).isFalse();
        assertThat(block.fallDamage()).isFalse();
        assertThat(block.naturalRegen()).isFalse();
        assertThat(block.blockReturnTicks()).isZero();
        assertThat(block.scoreOrder()).containsExactly("vermelho", "azul");
    }

    @Test
    void lastStandingModesNeverRespawn() {
        assertThat(modes.rules("classic").respawns()).isFalse();
        assertThat(modes.rules("sumo").respawns()).isFalse();
        assertThat(modes.rules("bed_fight").respawns()).isTrue();
        assertThat(modes.rules("block_sumo").lives()).isEqualTo(5);
    }

    @Test
    void theGladiatorHgVariantsUseTheirOwnKit() {
        assertThat(modes.require("gladiator_hg_2v2").kit()).isEqualTo("gladiator_hg");
        assertThat(modes.require("gladiator_2v2").kit()).isEqualTo("gladiator");
        assertThat(modes.modesOf("uhc")).extracting(DuelMode::id).containsExactly("uhc", "uhc_2v2", "uhc_4v4", "uhc_build");
    }

    @Test
    void aModeOfAnUnknownFamilyIsRefused() {
        MemoryConfiguration broken = new MemoryConfiguration();
        broken.set("modes.solo.family", "nada");

        assertThatThrownBy(() -> DuelModes.from(broken)).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("nada");
    }

    @Test
    void anUnknownStyleIsRefused() {
        MemoryConfiguration broken = new MemoryConfiguration();
        broken.set("families.estranho.style", "voando");

        assertThatThrownBy(() -> DuelModes.from(broken)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void effectsReadTheirAmplifier() {
        assertThat(FamilyRules.Effect.parse("speed")).isEqualTo(new FamilyRules.Effect("SPEED", 0));
        assertThat(FamilyRules.Effect.parse(" jump : 2 ")).isEqualTo(new FamilyRules.Effect("JUMP", 2));
        assertThat(List.of(DuelStyle.values())).extracting(DuelStyle::respawns).containsExactly(false, true, false, false, true, true, true, false);
    }
}
