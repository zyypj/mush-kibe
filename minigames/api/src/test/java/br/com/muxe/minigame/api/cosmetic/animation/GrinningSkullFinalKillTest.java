package br.com.muxe.minigame.api.cosmetic.animation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Slot;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.List;
import java.util.Random;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

class GrinningSkullFinalKillTest {

    private static final Vec VICTIM = new Vec(10.5, 19, 17.5);
    private static final Vec AWAY_FROM_KILLER = new Vec(0, 0, -1);

    private static Timeline start(RecordingStage stage) {
        Timeline timeline = new Timeline();
        new GrinningSkullFinalKill().script(Scene.at(VICTIM, AWAY_FROM_KILLER), stage, timeline, new Random(9));
        return timeline;
    }

    private static void run(Timeline timeline, int from, int until) {
        for (int tick = from; tick <= until; tick++) {
            timeline.run(tick);
        }
    }

    private static RecordingStage.FakeActor skull(RecordingStage stage) {
        return stage.actors.stream().filter(actor -> actor.type.equals("ArmorStand") && actor.style.equals(GrinningSkull.STYLE)).findFirst().orElseThrow();
    }

    private static List<RecordingStage.FakeActor> guards(RecordingStage stage) {
        return stage.actors.stream().filter(actor -> actor.type.equals("ArmorStand") && actor.style.equals(OrbitingSkull.STYLE)).toList();
    }

    @Test
    void itIsTheCaveiraEffectAndLastsSeventySevenTicks() {
        Timeline timeline = start(new RecordingStage(block -> false));

        assertThat(new GrinningSkullFinalKill().id()).isEqualTo("caveira");
        assertThat(timeline.length()).isEqualTo(77);
    }

    @Test
    void theKillBurstsIntoBlackSmokeWithAWitherCry() {
        RecordingStage stage = new RecordingStage(block -> false);

        run(start(stage), 0, 0);

        assertThat(stage.sounds).containsExactly("mob.wither.shoot", "random.explode", "mob.skeleton.say");
        assertThat(stage.particles).containsEntry("SMOKE_LARGE", 2)
            .containsEntry("REDSTONE", GrinningSkullFinalKill.OPENING_DUST + GrinningSkullFinalKill.GROUND_DUST);
    }

    @Test
    void aSkeletonSkullSpinsUpOutOfTheGroundAndStopsFacingTheKiller() {
        RecordingStage stage = new RecordingStage(block -> false);
        Timeline timeline = start(stage);

        run(timeline, 0, 0);
        RecordingStage.FakeActor skull = skull(stage);
        assertThat(skull.equipment).containsEntry(Slot.HELMET, Material.SKULL_ITEM);
        assertThat(skull.equipmentData).containsEntry(Slot.HELMET, GrinningSkull.SKELETON);
        assertThat(skull.position.y()).isLessThan(VICTIM.y() - 1.5);

        run(timeline, 1, 4);
        assertThat(skull.yaw).isNotCloseTo(0f, offset(10f));

        run(timeline, 5, GrinningSkull.RISE_TICKS - 1);
        assertThat(skull.position.y()).isCloseTo(VICTIM.y() + GrinningSkull.RISE - GrinningSkull.BELOW, offset(1e-9));
        assertThat(skull.yaw).isCloseTo(Vec.ZERO.yawTowards(AWAY_FROM_KILLER.multiply(-1)), offset(1e-3f));
    }

    @Test
    void fourWitherSkullsCircleTheVictimWhileRisingAndVanishAtTheLunge() {
        RecordingStage stage = new RecordingStage(block -> false);
        Timeline timeline = start(stage);

        run(timeline, 0, 20);

        assertThat(guards(stage)).hasSize(4).allSatisfy(guard -> {
            assertThat(guard.equipmentData).containsEntry(Slot.HELMET, OrbitingSkull.WITHER);
            assertThat(Math.hypot(guard.position.x() - VICTIM.x(), guard.position.z() - VICTIM.z())).isCloseTo(OrbitingSkull.RADIUS, offset(1e-9));
            assertThat(guard.position.y()).isCloseTo(VICTIM.y() + OrbitingSkull.RISE - OrbitingSkull.BELOW, offset(1e-9));
        });

        run(timeline, 21, GrinningSkullFinalKill.LUNGE);

        assertThat(guards(stage)).allMatch(RecordingStage.FakeActor::removed);
    }

    @Test
    void theSkullCacklesFiveTimesAndOpensItsJawWhileBonesFlyOut() {
        RecordingStage stage = new RecordingStage(block -> false);

        run(start(stage), 0, GrinningSkullFinalKill.LUNGE - 1);

        assertThat(stage.sounds).filteredOn("mob.skeleton.hurt"::equals).hasSize(5);
        for (int index = 0; index < stage.sounds.size(); index++) {
            if (stage.sounds.get(index).equals("mob.skeleton.hurt")) {
                assertThat(stage.pitches.get(index)).isBetween(SoundPitch.of(32), SoundPitch.of(50));
            }
        }
        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("Item:BONE")).hasSize(GrinningSkullFinalKill.BONES);
        assertThat(skull(stage).pose).isNotNull();
    }

    @Test
    void theSkullLungesAtTheKillerWithAScream() {
        RecordingStage stage = new RecordingStage(block -> false);
        Timeline timeline = start(stage);

        run(timeline, 0, GrinningSkullFinalKill.LUNGE + 2);

        RecordingStage.FakeActor skull = skull(stage);
        assertThat(skull.position.z()).isCloseTo(VICTIM.z() + GrinningSkull.REACH, offset(1e-9));
        assertThat(skull.pose.head()).isEqualTo(new Vec(GrinningSkull.SNARL, 0, 0));
        assertThat(stage.sounds).contains("mob.ghast.scream", "mob.endermen.scream", "mob.wither.spawn");
    }

    @Test
    void theSkullShattersIntoBonesAndWitherSkullsThatAreClearedAtTheEnd() {
        RecordingStage stage = new RecordingStage(block -> false);
        Timeline timeline = start(stage);

        run(timeline, 0, GrinningSkullFinalKill.SHATTER);

        assertThat(skull(stage).removed()).isTrue();
        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("Item:SKULL_ITEM")).hasSize(4);
        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("Item:BONE")).hasSize(GrinningSkullFinalKill.BONES + 12);
        assertThat(stage.particles).containsEntry("EXPLOSION_LARGE", 1);
        assertThat(stage.sounds).contains("mob.skeleton.death", "mob.zombie.woodbreak");

        run(timeline, GrinningSkullFinalKill.SHATTER + 1, timeline.length());

        assertThat(stage.alive()).isZero();
    }
}
