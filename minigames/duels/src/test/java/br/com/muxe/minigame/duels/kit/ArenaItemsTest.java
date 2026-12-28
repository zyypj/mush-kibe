package br.com.muxe.minigame.duels.kit;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.duels.DuelsPlugin;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

class ArenaItemsTest {

    private final LocalizedConfig texts = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");

    @Test
    void theBonusItemsAreTheRecordedOnesAndTheSwordLastsTwoHits() {
        ConfigurationSection bonus = texts.standard().getConfigurationSection("arena-items.bonus");

        assertThat(bonus.getKeys(false).stream().map(id -> bonus.getString(id + ".material"))).containsExactly("FIREBALL", "TNT", "WOOD_SWORD", "EGG", "SNOW_BALL");
        assertThat(bonus.getKeys(false).stream().map(id -> bonus.getInt(id + ".amount", 1))).containsExactly(1, 1, 1, 4, 8);
        assertThat(bonus.getInt("repulsion-sword.data")).isEqualTo(58);
        assertThat(bonus.getInt("repulsion-sword.enchantments.KNOCKBACK")).isEqualTo(1);
        assertThat(bonus.getString("fireball.name")).isEqualTo("&cBola de Fogo");
    }

    @Test
    void theSpecialItemsAreTheJackhammerAndTheBlockadeInTheLanguageOfTheReader() {
        ArenaItems portuguese = specials(Language.PORTUGUESE);
        ArenaItems english = specials(Language.ENGLISH);

        assertThat(portuguese.bonus()).isEmpty();
        assertThat(portuguese.special()).extracting(ItemBuilder::material).containsExactly(Material.STONE_AXE, Material.BARRIER);
        assertThat(portuguese.special()).extracting(ItemBuilder::name).containsExactly("§5Jackhammer", "§dBloqueio");
        assertThat(portuguese.special().getLast().amount()).isEqualTo(2);
        assertThat(english.special()).extracting(ItemBuilder::name).containsExactly("§5Jackhammer", "§dBlockade");
        assertThat(ArenaItems.from(null).special()).isEmpty();
    }

    private ArenaItems specials(Language language) {
        ConfigurationSection section = texts.in(language).getConfigurationSection("arena-items");
        section.set("bonus", null);
        return ArenaItems.from(section);
    }
}
