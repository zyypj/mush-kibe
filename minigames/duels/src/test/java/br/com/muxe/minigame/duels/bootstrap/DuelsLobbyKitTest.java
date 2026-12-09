package br.com.muxe.minigame.duels.bootstrap;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.minigame.duels.kit.Kit;
import br.com.muxe.minigame.duels.kit.KitItem;
import br.com.muxe.minigame.duels.kit.Kits;
import br.com.muxe.minigame.duels.mode.DuelModes;
import br.com.muxe.minigame.duels.mode.FamilyRules;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class DuelsLobbyKitTest {

    private static final KitItem SWORD = new KitItem(ItemBuilder.of(Material.DIAMOND_SWORD), false);

    @Test
    void theFamilyMenuEditsTheKitOfTheFamilyOrOfItsFirstModeWithOne() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("families.gladiator.name", "Gladiator");
        config.set("families.lava.name", "Lava");
        config.set("modes.gladiator_hg.family", "gladiator");
        config.set("modes.gladiator_hg.kit", "gladiator_hg");
        config.set("modes.lava.family", "lava");
        DuelModes modes = DuelModes.from(config);
        Kits kits = new Kits(Map.of("gladiator_hg", new Kit("gladiator_hg", List.of(), Optional.empty(), Map.of(36, SWORD)), "lava", Kit.empty("lava")));

        assertThat(modes.families()).extracting(FamilyRules::id).contains("gladiator", "lava");
        assertThat(DuelsLobby.kitOf(modes, kits, "gladiator")).isEqualTo("gladiator_hg");
        assertThat(DuelsLobby.kitOf(modes, kits, "lava")).isEqualTo("lava");
    }
}
