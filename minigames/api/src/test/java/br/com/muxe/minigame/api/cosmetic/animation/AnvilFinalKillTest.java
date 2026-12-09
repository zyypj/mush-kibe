package br.com.muxe.minigame.api.cosmetic.animation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.Random;
import org.junit.jupiter.api.Test;

class AnvilFinalKillTest {

    private final Vec victim = new Vec(10.5, 19, 17.5);

    @Test
    void theAnvilFallsFasterEveryTickAndReachesTheGroundOnTheImpactTick() {
        assertThat(AnvilFinalKill.height(0)).isEqualTo(10);
        assertThat(AnvilFinalKill.height(1)).isCloseTo(9.1875, offset(1e-9));
        assertThat(AnvilFinalKill.height(1) - AnvilFinalKill.height(2)).isLessThan(AnvilFinalKill.height(6) - AnvilFinalKill.height(7));
        assertThat(AnvilFinalKill.height(AnvilFinalKill.IMPACT)).isPositive().isLessThan(0.3);
        assertThat(AnvilFinalKill.height(AnvilFinalKill.IMPACT + 1)).isZero();
    }

    @Test
    void aSkeletonStandsInPlaceOfTheVictimUnderAnAnvilTenBlocksUp() {
        RecordingStage stage = new RecordingStage(block -> false);
        Timeline timeline = new Timeline();
        new AnvilFinalKill().script(Scene.at(victim, new Vec(0, 0, 1)), stage, timeline, new Random(4));

        timeline.run(0);

        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("Skeleton")).singleElement()
            .satisfies(skeleton -> assertThat(skeleton.position).isEqualTo(victim));
        RecordingStage.FakeActor anvil = stage.actors.stream().filter(actor -> actor.type.equals("FallingBlock:ANVIL:2")).findFirst().orElseThrow();
        assertThat(anvil.vehicle).isInstanceOf(RecordingStage.FakeActor.class);
        assertThat(((RecordingStage.FakeActor) anvil.vehicle).position.y()).isCloseTo(victim.y() + 9.1875, offset(1e-9));
        assertThat(stage.sounds).containsExactly("mob.skeleton.say", "random.anvil_use");
    }

    @Test
    void theImpactCrushesTheSkeletonIntoASkullAndElevenBones() {
        RecordingStage stage = new RecordingStage(block -> false);
        Timeline timeline = new Timeline();
        new AnvilFinalKill().script(Scene.at(victim, new Vec(0, 0, 1)), stage, timeline, new Random(4));

        for (int tick = 0; tick <= AnvilFinalKill.IMPACT; tick++) {
            timeline.run(tick);
        }

        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("Skeleton")).allMatch(RecordingStage.FakeActor::removed);
        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("Item:SKULL_ITEM")).hasSize(1);
        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("Item:BONE")).hasSize(11);
        assertThat(stage.particles).containsEntry("FLAME", AnvilFinalKill.FLAMES).containsEntry("SMOKE_NORMAL", AnvilFinalKill.IMPACT)
            .containsKeys("BLOCK_DUST", "ITEM_CRACK", "SMOKE_LARGE");
        assertThat(stage.sounds).contains("random.anvil_land", "mob.endermen.scream", "mob.skeleton.death", "mob.zombie.woodbreak");
    }

    @Test
    void piecesFlyOutAndUpWithinTheRecordedSpeeds() {
        Random random = new Random(8);
        for (int piece = 0; piece < 50; piece++) {
            Vec velocity = AnvilFinalKill.scatter(piece * 30, random);
            assertThat(Math.hypot(velocity.x(), velocity.z())).isBetween(AnvilFinalKill.PIECE_MIN_PUSH, AnvilFinalKill.PIECE_MAX_PUSH);
            assertThat(velocity.y()).isBetween(AnvilFinalKill.PIECE_MIN_LIFT, AnvilFinalKill.PIECE_MAX_LIFT);
        }
    }

    @Test
    void everythingIsGoneWhenTheSceneEnds() {
        RecordingStage stage = new RecordingStage(block -> false);
        Timeline timeline = new Timeline();
        new AnvilFinalKill().script(Scene.at(victim, new Vec(0, 0, 1)), stage, timeline, new Random(4));

        for (int tick = 0; tick <= timeline.length(); tick++) {
            timeline.run(tick);
        }

        assertThat(timeline.length()).isEqualTo(AnvilFinalKill.CLEAR_PIECES);
        assertThat(stage.particles).containsEntry("CLOUD", 2);
        assertThat(stage.alive()).isZero();
    }
}
