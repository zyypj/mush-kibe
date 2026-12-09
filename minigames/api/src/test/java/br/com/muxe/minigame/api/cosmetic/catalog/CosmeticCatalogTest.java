package br.com.muxe.minigame.api.cosmetic.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class CosmeticCatalogTest {

    @Test
    void aCosmeticWithItsOwnPriceIgnoresThePriceOfItsStars() throws InvalidConfigurationException {
        YamlConfiguration section = new YamlConfiguration();
        section.loadFromString(String.join("\n",
            "prices:",
            "  \"2\": 400",
            "cosmetics:",
            "  caveira:",
            "    icon:",
            "      material: SKULL_ITEM",
            "    stars: 2",
            "    availability: SALE",
            "    price: 350",
            "  bigorna:",
            "    icon:",
            "      material: ANVIL",
            "    stars: 2",
            "    availability: SALE"));

        CosmeticCatalog catalog = CosmeticCatalog.from(section, "cosmetics", "duels-vitoria", id -> true);

        assertThat(catalog.price(catalog.find("caveira").orElseThrow())).isEqualTo(350);
        assertThat(catalog.price(catalog.find("bigorna").orElseThrow())).isEqualTo(400);
    }
}
