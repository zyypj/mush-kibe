package br.com.muxe.minigame.duels.kit;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class KitLayoutTest {

    private static final Map<Integer, String> KIT = Map.of(36, "sword", 37, "rod", 4, "cocoa", 5, "cocoa", 0, "bow");

    @Test
    void leavingEveryItemInPlaceKeepsTheDefaultLayout() {
        assertThat(KitLayout.of(KIT, KIT)).contains(KitLayout.DEFAULT);
    }

    @Test
    void movedItemsRememberWhereTheyCameFrom() {
        KitLayout layout = KitLayout.of(KIT, Map.of(37, "sword", 36, "rod", 4, "cocoa", 5, "cocoa", 44, "bow")).orElseThrow();

        assertThat(layout.sources()).isEqualTo(Map.of(37, 36, 36, 37, 4, 4, 5, 5, 44, 0));
        assertThat(layout.fits(KIT.keySet())).isTrue();
    }

    @Test
    void equalItemsAreInterchangeable() {
        KitLayout layout = KitLayout.of(KIT, Map.of(36, "sword", 37, "rod", 40, "cocoa", 5, "cocoa", 0, "bow")).orElseThrow();

        assertThat(layout.sources()).containsEntry(40, 4).containsEntry(5, 5);
    }

    @Test
    void aMissingOrForeignItemCannotBeSaved() {
        assertThat(KitLayout.of(KIT, Map.of(36, "sword", 37, "rod", 4, "cocoa", 5, "cocoa"))).isEmpty();
        assertThat(KitLayout.of(KIT, Map.of(36, "sword", 37, "rod", 4, "cocoa", 5, "cocoa", 0, "dirt"))).isEmpty();
        assertThat(KitLayout.of(KIT, Map.of(36, "sword", 37, "rod", 4, "cocoa", 5, "cocoa", 30, "bow"))).isEmpty();
    }

    @Test
    void theEditorShowsEachItemWhereTheLayoutPutsIt() {
        KitLayout layout = new KitLayout(Map.of(37, 36, 36, 37));

        assertThat(layout.editorSources(Set.of(36, 37))).isEqualTo(Map.of(37, 36, 36, 37));
        assertThat(KitLayout.DEFAULT.editorSources(Set.of(36, 37))).isEqualTo(Map.of(36, 36, 37, 37));
        assertThat(layout.editorSources(Set.of(36, 37, 38))).isEqualTo(Map.of(36, 36, 37, 37, 38, 38));
    }
}
