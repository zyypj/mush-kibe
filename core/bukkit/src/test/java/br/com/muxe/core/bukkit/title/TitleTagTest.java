package br.com.muxe.core.bukkit.title;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TitleTagTest {

    private final UUID ana = UUID.randomUUID();
    private final UUID bia = UUID.randomUUID();
    private final RecordedPackets packets = new RecordedPackets();
    private final TitleTag tag = new TitleTag(packets);
    private final TitleTag.Spot feet = new TitleTag.Spot(0.5, 64, 0.5);

    @Test
    void everyLineIsOneEntityStackedOnTheSameColumnSoTheImageNeverSplits() {
        tag.sync(Map.of(ana, List.of("top", "middle", "bottom")), feet, 0.25);

        assertThat(packets.sent).containsExactly(
            "spawn " + ana + " 1 0.5 64.5 0.5 top",
            "spawn " + ana + " 2 0.5 64.25 0.5 middle",
            "spawn " + ana + " 3 0.5 64.0 0.5 bottom");
    }

    @Test
    void movingOnlyTeleportsAndAChangedLineIsOnlyRenamed() {
        tag.sync(Map.of(ana, List.of("a", "b")), feet, 0.25);
        packets.sent.clear();

        tag.sync(Map.of(ana, List.of("a", "c")), feet.raised(1), 0.25);
        tag.sync(Map.of(ana, List.of("a", "c")), feet.raised(1), 0.25);

        assertThat(packets.sent).containsExactly(
            "move " + ana + " 1 0.5 65.25 0.5",
            "move " + ana + " 2 0.5 65.0 0.5",
            "rename " + ana + " 2 c");
    }

    @Test
    void viewersGetTheirOwnLanguageAndThoseWhoLeaveLoseTheTag() {
        tag.sync(Map.of(ana, List.of("Desde 2021"), bia, List.of("Since 2021")), feet, 0.25);
        packets.sent.clear();

        tag.sync(Map.of(bia, List.of("Since 2021")), feet, 0.25);
        tag.clear();

        assertThat(packets.sent).containsExactly("destroy " + ana + " [1]", "destroy " + bia + " [1]");
        assertThat(tag.shownTo(bia)).isFalse();
    }

    @Test
    void aTitleWithAnotherNumberOfLinesIsRebuiltAndAnEmptyOneShowsNothing() {
        tag.sync(Map.of(ana, List.of("one")), feet, 0.25);
        packets.sent.clear();

        tag.sync(Map.of(ana, List.of("one", "two")), feet, 0.25);
        tag.sync(Map.of(ana, List.of()), feet, 0.25);

        assertThat(packets.sent).containsExactly(
            "destroy " + ana + " [1]",
            "spawn " + ana + " 1 0.5 64.25 0.5 one",
            "spawn " + ana + " 2 0.5 64.0 0.5 two",
            "destroy " + ana + " [1, 2]");
    }

    private static final class RecordedPackets implements TitlePackets {

        private final List<String> sent = new ArrayList<>();
        private int next;

        @Override
        public int create() {
            return ++next;
        }

        @Override
        public void spawn(UUID viewer, int id, TitleTag.Spot spot, String line) {
            sent.add("spawn " + viewer + " " + id + " " + spot.x() + " " + spot.y() + " " + spot.z() + " " + line);
        }

        @Override
        public void move(UUID viewer, int id, TitleTag.Spot spot) {
            sent.add("move " + viewer + " " + id + " " + spot.x() + " " + spot.y() + " " + spot.z());
        }

        @Override
        public void rename(UUID viewer, int id, String line) {
            sent.add("rename " + viewer + " " + id + " " + line);
        }

        @Override
        public void destroy(UUID viewer, List<Integer> ids) {
            sent.add("destroy " + viewer + " " + ids);
        }
    }
}
