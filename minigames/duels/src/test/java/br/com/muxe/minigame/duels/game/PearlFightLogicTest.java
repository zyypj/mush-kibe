package br.com.muxe.minigame.duels.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PearlFightLogicTest {

    private static final String FORMAT = "{player}: &4{filled}&7{empty}";
    private static final int TEN_SECONDS = 200;

    private final UUID owner = UUID.nameUUIDFromBytes("tadeu".getBytes());
    private final Recorder recorder = new Recorder();
    private FadingBlocks<String, String> blocks;

    @BeforeEach
    void placeAWool() {
        blocks = new FadingBlocks<>(new BlockFade(TEN_SECONDS), recorder);
        blocks.place(owner, "block", "wool");
    }

    @Test
    void everyLifeIsOneHeartOfHealth() {
        assertThat(LifeHearts.health(3)).isEqualTo(6.0);
        assertThat(LifeHearts.health(1)).isEqualTo(2.0);
        assertThat(LifeHearts.health(0)).isEqualTo(2.0);
    }

    @Test
    void theBoardShowsTheLivesLeftInRedAndTheLostOnesInGrey() {
        assertThat(LifeHearts.line(FORMAT, "§ctadeu", 3, 3)).isEqualTo("§ctadeu: &4❤❤❤&7");
        assertThat(LifeHearts.line(FORMAT, "§9tadeudobw", 2, 3)).isEqualTo("§9tadeudobw: &4❤❤&7❤");
        assertThat(LifeHearts.line(FORMAT, "§9tadeudobw", 0, 3)).isEqualTo("§9tadeudobw: &4&7❤❤❤");
    }

    @Test
    void thePlacedBlockCracksInTenStagesAndComesBackAfterTenSeconds() {
        tick(TEN_SECONDS - 1);

        assertThat(recorder.calls).containsExactly("crack 0", "crack 1", "crack 2", "crack 3", "crack 4", "crack 5", "crack 6", "crack 7", "crack 8", "crack 9");
        assertThat(blocks.standing("block")).isTrue();

        tick(1);

        assertThat(recorder.calls).endsWith("remove block", "give wool");
        assertThat(blocks.standing("block")).isFalse();
    }

    @Test
    void theFirstCrackShowsAboutOneSecondAfterPlacing() {
        BlockFade fade = new BlockFade(TEN_SECONDS);

        assertThat(fade.stage(15)).isEqualTo(BlockFade.NO_CRACK);
        assertThat(fade.stage(20)).isZero();
        assertThat(fade.stage(111)).isEqualTo(5);
        assertThat(fade.stage(183)).isEqualTo(9);
    }

    @Test
    void aBlockBrokenEarlyStillComesBackOnlyWhenItsTenSecondsEnd() {
        tick(60);
        blocks.crush("block");
        recorder.calls.clear();

        tick(TEN_SECONDS - 61);
        assertThat(recorder.calls).isEmpty();

        tick(1);
        assertThat(recorder.calls).containsExactly("give wool");
    }

    @Test
    void aBlockPlacedWhereABrokenOneWasFadesOnItsOwn() {
        tick(100);
        blocks.crush("block");
        blocks.place(owner, "block", "new wool");

        tick(100);

        assertThat(recorder.calls).contains("give wool").doesNotContain("give new wool");
        assertThat(blocks.standing("block")).isTrue();
    }

    @Test
    void theBlocksOfAPlayerWithAFreshKitDisappearWithoutComingBack() {
        blocks.forgetOwner(owner);

        tick(TEN_SECONDS);

        assertThat(recorder.calls).endsWith("remove block").doesNotContain("give wool");
    }

    @Test
    void aBlockMayStartOlderOrBeHurriedAndThenGoesSooner() {
        blocks.place(null, "new", null, TEN_SECONDS - 2);
        blocks.hasten("block", TEN_SECONDS - 1);
        blocks.hasten("block", 5);

        tick(1);
        assertThat(blocks.standing("block")).isFalse();
        assertThat(blocks.standing("new")).isTrue();

        tick(1);
        assertThat(blocks.standing("new")).isFalse();
    }

    @Test
    void withoutATimeBlocksNeverFade() {
        assertThat(new BlockFade(0).enabled()).isFalse();
        assertThat(new BlockFade(0).stage(50)).isEqualTo(BlockFade.NO_CRACK);
        assertThat(new BlockFade(TEN_SECONDS).enabled()).isTrue();
    }

    private void tick(int times) {
        for (int tick = 0; tick < times; tick++) {
            blocks.tick();
        }
    }

    private static final class Recorder implements FadingBlocks.Effects<String, String> {

        private final List<String> calls = new ArrayList<>();

        @Override
        public void crack(String block, int crackId, int stage) {
            calls.add("crack " + stage);
        }

        @Override
        public void remove(String block, int crackId) {
            calls.add("remove " + block);
        }

        @Override
        public void giveBack(UUID owner, String item) {
            calls.add("give " + item);
        }
    }
}
