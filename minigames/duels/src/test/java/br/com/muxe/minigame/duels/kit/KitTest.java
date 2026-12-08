package br.com.muxe.minigame.duels.kit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.bukkit.configuration.MemoryConfiguration;
import org.junit.jupiter.api.Test;

class KitTest {

    private final KitItem sword = item("DIAMOND_SWORD");
    private final KitItem rod = item("FISHING_ROD");
    private final KitItem planks = item("WOOD");
    private final KitItem soup = item("MUSHROOM_SOUP");

    @Test
    void theEditorHotbarRowGoesToTheRealHotbarAndTheRestAboveIt() {
        assertThat(Kit.inventorySlot(36)).isZero();
        assertThat(Kit.inventorySlot(44)).isEqualTo(8);
        assertThat(Kit.inventorySlot(0)).isEqualTo(9);
        assertThat(Kit.inventorySlot(26)).isEqualTo(35);
        assertThatThrownBy(() -> Kit.inventorySlot(30)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void theDefaultLayoutKeepsEveryItemWhereTheKitPutsIt() {
        Kit kit = new Kit("uhc", List.of(), Optional.empty(), Map.of(36, sword, 37, rod, 0, planks));

        assertThat(kit.arranged(KitLayout.DEFAULT)).containsExactly(Map.entry(0, sword), Map.entry(1, rod), Map.entry(9, planks));
    }

    @Test
    void aSavedLayoutMovesTheItemsAround() {
        Kit kit = new Kit("uhc", List.of(), Optional.empty(), Map.of(36, sword, 37, rod));

        Map<Integer, KitItem> arranged = kit.arranged(KitLayout.parse("37:36,36:37"));

        assertThat(arranged).containsExactly(Map.entry(0, rod), Map.entry(1, sword));
    }

    @Test
    void aLayoutThatNoLongerFitsTheKitFallsBackToTheDefault() {
        Kit kit = new Kit("uhc", List.of(), Optional.empty(), Map.of(36, sword, 37, rod, 38, planks));

        assertThat(kit.arranged(KitLayout.parse("36:37,37:36"))).containsExactly(Map.entry(0, sword), Map.entry(1, rod), Map.entry(2, planks));
    }

    @Test
    void theFillerTakesEveryEmptySlot() {
        Kit kit = new Kit("gladiator", List.of(), Optional.of(soup), Map.of(36, sword));

        Map<Integer, KitItem> arranged = kit.arranged(KitLayout.DEFAULT);

        assertThat(arranged).hasSize(Kit.INVENTORY_SIZE);
        assertThat(arranged.get(0)).isSameAs(sword);
        assertThat(arranged.get(35)).isSameAs(soup);
    }

    @Test
    void kitsCannotUseTheGlassRowOfTheEditor() {
        assertThatThrownBy(() -> new Kit("x", List.of(), Optional.empty(), Map.of(30, sword))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void anEmptyKitHasNothingToEdit() {
        assertThat(Kit.from("sumo", null).editable()).isFalse();
        assertThat(Kit.empty("sky_wars").arranged(KitLayout.DEFAULT)).isEmpty();
    }

    @Test
    void layoutsSurviveTheirTextForm() {
        KitLayout layout = KitLayout.parse("40:36,36:40");

        assertThat(layout.text()).isEqualTo("36:40,40:36");
        assertThat(KitLayout.parse(layout.text())).isEqualTo(layout);
        assertThat(KitLayout.parse("lixo")).isEqualTo(KitLayout.DEFAULT);
        assertThat(KitLayout.parse("1:a")).isEqualTo(KitLayout.DEFAULT);
        assertThat(KitLayout.parse(null).isDefault()).isTrue();
    }

    @Test
    void aLayoutMustUseEveryKitItemOnceAndOnlyEditableSlots() {
        assertThat(KitLayout.parse("36:37,37:36").fits(Set.of(36, 37))).isTrue();
        assertThat(KitLayout.parse("36:36,37:36").fits(Set.of(36, 37))).isFalse();
        assertThat(KitLayout.parse("30:36,37:37").fits(Set.of(36, 37))).isFalse();
    }

    private static KitItem item(String material) {
        MemoryConfiguration section = new MemoryConfiguration();
        section.set("material", material);
        return KitItem.from(section);
    }
}
