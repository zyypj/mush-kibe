package br.com.muxe.minigame.api.cosmetic.animation;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ExplosionFinalKillTest {

    private final Vec victim = new Vec(10.5, 19, 17.5);

    @Test
    void aRedRocketBurstsOverTheVictimWhileTheFirstTntIsLit() {
        RecordingStage stage = new RecordingStage(block -> false);
        Timeline timeline = new Timeline();
        new ExplosionFinalKill().script(Scene.at(victim, new Vec(0, 0, 1)), stage, timeline, new Random(3));

        timeline.run(0);

        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("Firework")).singleElement()
            .satisfies(rocket -> assertThat(rocket.position).isEqualTo(victim.add(0, 1, 0)));
        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("PrimedTnt")).hasSize(1);
        assertThat(stage.sounds).containsExactlyInAnyOrder("fireworks.launch", "creeper.primed");
    }

    @Test
    void theThreeTntsBlowUpAtTheRecordedTicksAndLeaveNothingBehind() {
        RecordingStage stage = new RecordingStage(block -> false);
        Timeline timeline = new Timeline();
        new ExplosionFinalKill().script(Scene.at(victim, new Vec(0, 0, 1)), stage, timeline, new Random(3));

        for (int tick = 0; tick < 19; tick++) {
            timeline.run(tick);
        }
        assertThat(stage.particles).doesNotContainKey("EXPLOSION_HUGE");
        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("PrimedTnt")).hasSize(3);

        for (int tick = 19; tick <= timeline.length(); tick++) {
            timeline.run(tick);
        }

        assertThat(timeline.length()).isEqualTo(30);
        assertThat(stage.particles).containsEntry("EXPLOSION_HUGE", 3);
        assertThat(stage.sounds).filteredOn("random.explode"::equals).hasSize(3);
        assertThat(stage.alive()).isZero();
    }

    @Test
    void itKeepsItsOwnIdApartFromTheTntExplosion() {
        assertThat(new ExplosionFinalKill().id()).isEqualTo("explosao").isNotEqualTo(new TntExplosionFinalKill().id());
    }
}
