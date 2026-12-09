package br.com.muxe.minigame.api.cosmetic.animation;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.BlockChange;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

class AnvilVictoryTest {

    private static final int FLOOR = 10;
    private final Vec origin = new Vec(0.5, FLOOR, 0.5);

    @Test
    void anAnvilDropsFromTwentyFiveBlocksUpAndSpeedsUpUntilItLands() {
        assertThat(FallingAnvil.height(0)).isEqualTo(FallingAnvil.HEIGHT);
        assertThat(FallingAnvil.height(1) - FallingAnvil.height(2)).isLessThan(FallingAnvil.height(10) - FallingAnvil.height(11));
        assertThat(FallingAnvil.FALL_TICKS).isEqualTo(19);
        assertThat(FallingAnvil.height(FallingAnvil.FALL_TICKS - 1)).isPositive();
        assertThat(FallingAnvil.height(FallingAnvil.FALL_TICKS)).isZero();
    }

    @Test
    void eachImpactDigsTheColumnAndItsRimAndTheNextAnvilLandsDeeper() {
        RecordingStage stage = new RecordingStage(block -> block[1] < FLOOR);
        Quarry quarry = new Quarry(stage, new Random(2));

        quarry.crush(0, FLOOR - 1, 0);

        assertThat(stage.bulk).hasSize(6).allMatch(change -> change.material() == Material.AIR);
        assertThat(stage.bulk).extracting(BlockChange::y).containsOnly(FLOOR - 1, FLOOR - 2);
        assertThat(quarry.solid(0, FLOOR - 1, 0)).isFalse();
        assertThat(quarry.solid(1, FLOOR - 1, 0)).isFalse();
        assertThat(quarry.solid(1, FLOOR - 2, 0)).isTrue();
        assertThat(AnvilVictory.landing(quarry, new Vec(0.5, FLOOR, 0.5), FLOOR)).hasValue(FLOOR - 2);
        assertThat(AnvilVictory.landing(quarry, new Vec(1.5, FLOOR, 0.5), FLOOR)).hasValue(FLOOR - 1);
    }

    @Test
    void theTwoColumnBlocksAreThrownOutAndCrumbleWhereTheyLand() {
        RecordingStage stage = new RecordingStage(block -> block[1] < FLOOR);
        Quarry quarry = new Quarry(stage, new Random(2));
        quarry.crush(0, FLOOR - 1, 0);

        quarry.update();
        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("FallingBlock:STONE:0")).hasSize(2);
        assertThat(quarry.flying()).isEqualTo(2);

        for (int tick = 0; tick < 60 && quarry.flying() > 0; tick++) {
            quarry.update();
        }

        assertThat(quarry.flying()).isZero();
        assertThat(stage.alive()).isZero();
        assertThat(stage.sounds).filteredOn("dig.stone"::equals).hasSize(2);
        assertThat(Quarry.landingSound(Material.WOOL)).isEqualTo("dig.cloth");
    }

    @Test
    void anvilsRainForTheWholeSceneAndNothingIsLeftAtTheEnd() {
        RecordingStage stage = new RecordingStage(block -> block[1] < FLOOR);
        Timeline timeline = new Timeline();
        new AnvilVictory().script(Scene.at(origin, new Vec(0, 0, 1)), stage, timeline, new Random(6));

        for (int tick = 0; tick <= timeline.length(); tick++) {
            timeline.run(tick);
        }

        assertThat(timeline.length()).isEqualTo(AnvilVictory.LENGTH);
        int drops = (AnvilVictory.LAST_DROP - AnvilVictory.FIRST_DROP) / AnvilVictory.DROP_EVERY + 1;
        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("FallingBlock:ANVIL:2")).hasSizeGreaterThanOrEqualTo(drops);
        assertThat(stage.sounds).filteredOn("random.anvil_land"::equals).hasSizeGreaterThan(drops);
        assertThat(stage.bulk).isNotEmpty();
        assertThat(stage.alive()).isZero();
    }

    @Test
    void anvilsKeepClearOfTheWinnerWhereverTheyWalk() {
        UUID winner = UUID.randomUUID();
        RecordingStage stage = new RecordingStage(block -> block[1] < FLOOR);
        Vec walkedTo = new Vec(12.5, FLOOR, 12.5);
        stage.eyesOf.put(winner, walkedTo.add(0, Riders.EYE_HEIGHT, 0));
        Timeline timeline = new Timeline();
        new AnvilVictory().script(new Scene(origin, new Vec(0, 0, 1), Optional.empty(), List.of(winner)), stage, timeline, new Random(6));

        for (int tick = 0; tick <= timeline.length(); tick++) {
            timeline.run(tick);
        }

        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("FallingBlock:ANVIL:2")).isNotEmpty()
            .allSatisfy(anvil -> assertThat(Math.hypot(anvil.position.x() - walkedTo.x(), anvil.position.z() - walkedTo.z())).isGreaterThanOrEqualTo(AnvilVictory.MIN_AWAY));
    }
}
