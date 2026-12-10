package br.com.muxe.core.bukkit.npc.placed;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.command.framework.FakeSender;
import br.com.muxe.core.bukkit.menu.button.MenuOpener;
import br.com.muxe.core.common.placement.domain.HeldItem;
import br.com.muxe.core.common.placement.domain.NpcAction;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

class PlacedNpcsTest {

    private final List<String> opened = new ArrayList<>();
    private final MenuOpener menus = (player, game, menu) -> opened.add(game + "/" + menu) && !menu.equals("missing");
    private final Player player = FakeSender.named("ana").player();

    @Test
    void theItemInHandIsAOneEightItemWithItsData() {
        ItemStack wool = PlacedNpcs.hand(new HeldItem("WOOL", 14)).orElseThrow();
        ItemStack soup = PlacedNpcs.hand(new HeldItem("mushroom_soup", 0)).orElseThrow();

        assertThat(wool.getType()).isEqualTo(Material.WOOL);
        assertThat(wool.getDurability()).isEqualTo((short) 14);
        assertThat(wool.getAmount()).isEqualTo(1);
        assertThat(soup.getType()).isEqualTo(Material.MUSHROOM_SOUP);
    }

    @Test
    void unknownMaterialsAndAirHoldNothing() {
        assertThat(PlacedNpcs.hand(new HeldItem("NETHERITE_SWORD", 0))).isEmpty();
        assertThat(PlacedNpcs.hand(new HeldItem("AIR", 0))).isEmpty();
    }

    @Test
    void aGameNpcWithAMenuOpensThatPlayMenu() {
        assertThat(PlacedNpcs.openedMenu(menus, player, NpcAction.game("duels", "the_bridge"))).isTrue();
        assertThat(PlacedNpcs.openedMenu(menus, player, NpcAction.parse("bedwars:mode:solo"))).isTrue();

        assertThat(opened).containsExactly("duels/the_bridge", "bedwars/mode:solo");
    }

    @Test
    void aGameNpcWithoutAMenuOrWithAnUnknownOneSendsThePlayerToTheGame() {
        assertThat(PlacedNpcs.openedMenu(menus, player, NpcAction.game("skywars"))).isFalse();
        assertThat(PlacedNpcs.openedMenu(menus, player, NpcAction.game("duels", "missing"))).isFalse();

        assertThat(opened).containsExactly("duels/missing");
    }
}
