package br.com.muxe.core.bukkit.menu.button;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.command.framework.FakeSender;
import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.bukkit.menu.ClickContext;
import br.com.muxe.core.bukkit.network.GameConnector;
import br.com.muxe.core.bukkit.network.NetworkGateway;
import br.com.muxe.core.bukkit.shop.ShopAccess;
import br.com.muxe.core.common.server.ServerKind;
import br.com.muxe.core.common.testing.TestNetwork;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.junit.jupiter.api.Test;

class ButtonActionsTest {

    private final List<String> opened = new ArrayList<>();
    private final FakeSender sender = FakeSender.named("ana");
    private final ButtonActions actions = new ButtonActions(new GameConnector(MenuFixtures.servers(),
        new NetworkGateway(new TestNetwork().node("lobby-1", "lobby", ServerKind.LOBBY).start().bus()), Runnable::run, MenuFixtures.MESSAGES),
        new ShopAccess(Optional.empty(), MenuFixtures.MESSAGES), (player, game, menu) -> opened.add(game + "/" + menu) && !menu.equals("missing"));

    @Test
    void aGameButtonWithAMenuOpensThePlayMenuOfThatGame() {
        actions.run(click(), button(new ButtonAction(ButtonAction.Type.GAME, "duels", "the_bridge")));

        assertThat(opened).containsExactly("duels/the_bridge");
        assertThat(sender.messages()).isEmpty();
    }

    @Test
    void aGameButtonWithoutAMenuOrWithAnUnknownOneSendsThePlayerToTheGame() {
        actions.run(click(), button(ButtonAction.game("bedwars")));
        actions.run(click(), button(new ButtonAction(ButtonAction.Type.GAME, "duels", "missing")));

        assertThat(opened).containsExactly("duels/missing");
        assertThat(sender.messages()).hasSize(2);
    }

    private ClickContext click() {
        return new ClickContext(sender.player(), ClickType.LEFT, 0, null);
    }

    private static ConfiguredButton button(ButtonAction action) {
        return new ConfiguredButton("game", 0, ItemBuilder.of(Material.BED).name("Game"), action);
    }
}
