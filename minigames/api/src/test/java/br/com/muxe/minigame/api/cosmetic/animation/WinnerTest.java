package br.com.muxe.minigame.api.cosmetic.animation;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class WinnerTest {

    private final UUID winner = UUID.randomUUID();
    private final Scene scene = new Scene(new Vec(0.5, 27, 0.5), new Vec(0, 0, 1), Optional.empty(), List.of(winner, UUID.randomUUID()));

    @Test
    void theWinnerIsTheFirstRiderAndItsFeetAreWhereItStandsNow() {
        RecordingStage stage = new RecordingStage(block -> false);
        stage.eyesOf.put(winner, new Vec(8.5, 30 + Riders.EYE_HEIGHT, -4.5));

        assertThat(Winner.of(scene)).contains(winner);
        assertThat(Winner.feet(scene, stage)).isEqualTo(new Vec(8.5, 30, -4.5));
    }

    @Test
    void theWinnerFacesWhereItLooksFlattenedOnTheGround() {
        RecordingStage stage = new RecordingStage(block -> false);
        stage.lookOf.put(winner, new Vec(3, -4, 0));

        assertThat(Winner.facing(scene, stage)).isEqualTo(new Vec(1, 0, 0));
    }

    @Test
    void withoutRidersTheSceneItselfIsTheWinner() {
        Scene empty = Scene.at(new Vec(2.5, 40, 2.5), new Vec(-1, 0, 0));
        RecordingStage stage = new RecordingStage(block -> false);

        assertThat(Winner.of(empty)).isEmpty();
        assertThat(Winner.feet(empty, stage)).isEqualTo(empty.origin());
        assertThat(Winner.facing(empty, stage)).isEqualTo(empty.facing());
    }

    @Test
    void aStraightDownLookKeepsTheSceneFacing() {
        RecordingStage stage = new RecordingStage(block -> false);
        stage.lookOf.put(winner, new Vec(0, -1, 0));

        assertThat(Winner.facing(scene, stage)).isEqualTo(scene.facing());
    }
}
