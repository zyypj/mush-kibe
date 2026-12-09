package br.com.muxe.minigame.duels.lobby.kit;

import br.com.muxe.core.bukkit.menu.Menu;
import br.com.muxe.core.bukkit.text.Colors;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.minigame.duels.kit.Kit;
import br.com.muxe.minigame.duels.kit.KitItem;
import br.com.muxe.minigame.duels.kit.KitLayout;
import br.com.muxe.minigame.duels.kit.Kits;
import br.com.muxe.minigame.duels.profile.PlayerProfiles;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public final class KitEditor implements Listener {

    public static final int ROWS = 6;
    public static final int SEPARATOR_START = 27;
    public static final int SEPARATOR_END = 35;

    private final Localized<KitEditorSettings> settings;
    private final Kits kits;
    private final PlayerProfiles profiles;
    private final MessageCatalog messages;

    public KitEditor(Localized<KitEditorSettings> settings, Kits kits, PlayerProfiles profiles, MessageCatalog messages) {
        this.settings = settings;
        this.kits = kits;
        this.profiles = profiles;
        this.messages = messages;
    }

    public void openList(Player player, Consumer<Player> back) {
        KitEditorSettings current = settings.in(messages.language(player));
        Menu.Builder menu = Menu.builder(current.title()).rows(current.rows());
        for (Map.Entry<String, KitEditorSettings.Entry> entry : current.kits().entrySet()) {
            String kit = entry.getKey();
            if (kits.kit(kit).filter(Kit::editable).isEmpty()) {
                continue;
            }
            menu.button(entry.getValue().slot(), entry.getValue().icon().name(current.name().replace("{kit}", entry.getValue().name())).lore(current.lore()),
                context -> edit(context.player(), kit, current.title(), clicked -> openList(clicked, back)));
        }
        menu.button(current.back().slot(), current.back().item(), context -> back.accept(context.player()));
        menu.build().open(player);
    }

    public void edit(Player player, String kitId, String backTitle, Consumer<Player> back) {
        Optional<Kit> kit = kits.kit(kitId).filter(Kit::editable);
        if (kit.isEmpty()) {
            player.sendMessage(messages.get(player, "kit-none"));
            return;
        }
        Language language = messages.language(player);
        KitEditorSettings current = settings.in(language);
        KitEditorSettings.Editor editor = current.editor();
        Session session = new Session(kit.get(), back);
        Inventory inventory = Bukkit.createInventory(session, ROWS * 9, Colors.translate(editor.title().replace("{kit}", current.kitName(kitId))));
        session.inventory = inventory;
        arrange(inventory, kit.get(), profiles.layout(player.getUniqueId(), kitId));
        for (int slot = SEPARATOR_START; slot <= SEPARATOR_END; slot++) {
            inventory.setItem(slot, editor.separator().build());
        }
        inventory.setItem(editor.reset().slot(), editor.reset().item().build());
        inventory.setItem(editor.back().slot(), editor.back().item().lore(editor.back().item().lore().stream()
            .map(line -> line.replace("{menu}", backTitle)).toList()).build());
        inventory.setItem(editor.save().slot(), editor.save().item().build());
        player.openInventory(inventory);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof Session session) || !(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        int raw = event.getRawSlot();
        int size = event.getView().getTopInventory().getSize();
        boolean blockedClick = event.getClick() == ClickType.NUMBER_KEY || event.isShiftClick() || event.getClick() == ClickType.DROP
            || event.getClick() == ClickType.CONTROL_DROP || event.getAction() == InventoryAction.COLLECT_TO_CURSOR;
        if (raw < 0 || raw >= size || blockedClick || !Kit.editable(raw)) {
            event.setCancelled(true);
        }
        if (raw < 0 || raw >= size || Kit.editable(raw)) {
            return;
        }
        KitEditorSettings.Editor editor = settings.in(messages.language(player)).editor();
        if (raw == editor.save().slot()) {
            save(player, session);
        } else if (raw == editor.reset().slot()) {
            reset(player, session);
        } else if (raw == editor.back().slot()) {
            player.setItemOnCursor(null);
            session.back.accept(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof Session)) {
            return;
        }
        int size = event.getView().getTopInventory().getSize();
        if (event.getRawSlots().stream().anyMatch(slot -> slot >= size || !Kit.editable(slot))) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Session) {
            event.getPlayer().setItemOnCursor(null);
        }
    }

    private void save(Player player, Session session) {
        Map<Integer, ItemStack> kitItems = new HashMap<>();
        session.kit.items().forEach((slot, item) -> kitItems.put(slot, item.build(null)));
        Map<Integer, ItemStack> placed = new HashMap<>();
        for (int slot = 0; slot < session.inventory.getSize(); slot++) {
            ItemStack item = session.inventory.getItem(slot);
            if (Kit.editable(slot) && item != null && item.getType() != Material.AIR) {
                placed.put(slot, item);
            }
        }
        Optional<KitLayout> layout = KitLayout.of(key(kitItems), key(placed));
        if (layout.isEmpty() || player.getItemOnCursor() != null && player.getItemOnCursor().getType() != Material.AIR) {
            player.sendMessage(messages.get(player, "kit-invalid"));
            return;
        }
        profiles.saveLayout(player.getUniqueId(), session.kit.id(), layout.get());
        player.sendMessage(messages.get(player, "kit-saved"));
        session.back.accept(player);
    }

    private void reset(Player player, Session session) {
        player.setItemOnCursor(null);
        profiles.saveLayout(player.getUniqueId(), session.kit.id(), KitLayout.DEFAULT);
        arrange(session.inventory, session.kit, KitLayout.DEFAULT);
        player.sendMessage(messages.get(player, "kit-reset"));
    }

    private static void arrange(Inventory inventory, Kit kit, KitLayout layout) {
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (Kit.editable(slot)) {
                inventory.setItem(slot, null);
            }
        }
        layout.editorSources(kit.items().keySet()).forEach((slot, source) -> {
            KitItem item = kit.items().get(source);
            inventory.setItem(slot, item.build(null));
        });
    }

    private static Map<Integer, Stack> key(Map<Integer, ItemStack> items) {
        Map<Integer, Stack> keys = new HashMap<>();
        items.forEach((slot, item) -> keys.put(slot, new Stack(item)));
        return keys;
    }

    private record Stack(ItemStack item) {

        @Override
        public boolean equals(Object other) {
            return other instanceof Stack stack && item.isSimilar(stack.item) && item.getAmount() == stack.item.getAmount();
        }

        @Override
        public int hashCode() {
            return item.getType().hashCode();
        }
    }

    private static final class Session implements InventoryHolder {

        private final Kit kit;
        private final Consumer<Player> back;
        private Inventory inventory;

        private Session(Kit kit, Consumer<Player> back) {
            this.kit = kit;
            this.back = back;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
