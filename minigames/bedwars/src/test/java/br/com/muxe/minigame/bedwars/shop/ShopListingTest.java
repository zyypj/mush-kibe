package br.com.muxe.minigame.bedwars.shop;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.minigame.api.settings.HotbarItem;
import br.com.muxe.minigame.bedwars.room.RoomFixtures;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

class ShopListingTest {

    private final ShopCatalog catalog = ShopCatalog.from(RoomFixtures.CONFIG.getConfigurationSection("shop"));

    @Test
    void theQuickBuyIsNotACategoryAndListsNothingInAnyRoom() {
        assertThat(ShopService.listed(catalog, ShopCatalog.QUICK_BUY, false)).isEmpty();
        assertThat(ShopService.listed(catalog, ShopCatalog.QUICK_BUY, true)).isEmpty();
    }

    @Test
    void aCustomRoomAlsoListsTheCustomItemsOfTheCategory() {
        assertThat(ShopService.listed(catalog, "utilidades", false)).doesNotContain("troca-congelante");
        assertThat(ShopService.listed(catalog, "utilidades", true)).endsWith("troca-congelante", "ressurreicao");
    }

    @Test
    void obsidianIsSoldInEveryRoomAtTheEndOfTheBlocksWithoutALimit() {
        ShopCatalog.ShopItem obsidian = catalog.items().get("obsidian");

        assertThat(ShopService.listed(catalog, "blocos", false)).containsExactly("la", "argila", "vidro", "pedra-do-fim", "escada", "madeira", "obsidian");
        assertThat(obsidian.enabled()).isTrue();
        assertThat(obsidian.tiers().getFirst().price()).isEqualTo(4);
        assertThat(obsidian.amount()).isEqualTo(4);
    }

    @Test
    void theRoomMenuShowsTheRoomItemInTheLastRowOfTheQuickBuy() {
        assertThat(ShopService.ROOM_MENU_SLOT).isEqualTo(45);
        assertThat(ShopService.roomMenuIcon(new HotbarItem(7, "BREWING_STAND_ITEM", "&aMenu da sala &7(/menu)")).material()).isEqualTo(Material.BREWING_STAND_ITEM);
        assertThat(ShopService.roomMenuIcon(new HotbarItem(7, "BREWING_STAND_ITEM", "&aMenu da sala &7(/menu)")).name()).isEqualTo("§aMenu da sala §7(/menu)");
    }
}
