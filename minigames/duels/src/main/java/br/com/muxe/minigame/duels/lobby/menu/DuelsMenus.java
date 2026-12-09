package br.com.muxe.minigame.duels.lobby.menu;

import br.com.muxe.core.bukkit.credit.CreditFormat;
import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.bukkit.menu.Menu;
import br.com.muxe.core.bukkit.stats.LevelBadges;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.cqrs.command.CommandBus;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.core.common.result.Result;
import br.com.muxe.minigame.api.cosmetic.menu.MenuSlot;
import br.com.muxe.minigame.duels.lobby.DuelStatsCache;
import br.com.muxe.minigame.duels.lobby.LevelChat;
import br.com.muxe.minigame.duels.mode.DuelModes;
import br.com.muxe.minigame.duels.mode.FamilyRules;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import br.com.muxe.minigame.duels.profile.PlayerProfiles;
import br.com.muxe.minigame.duels.stats.application.command.RedeemStoredXpCommand;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.entity.Player;

public final class DuelsMenus {

    private final Localized<DuelsMenuSettings> settings;
    private final Localized<DuelModes> modes;
    private final LevelBadges badges;
    private final DuelStatsCache stats;
    private final PlayerProfiles profiles;
    private final CommandBus commands;
    private final Executor mainThread;
    private final MessageCatalog messages;
    private final Logger logger;
    private final Links links;

    public DuelsMenus(Localized<DuelsMenuSettings> settings, Localized<DuelModes> modes, LevelBadges badges, DuelStatsCache stats, PlayerProfiles profiles,
                      CommandBus commands, Executor mainThread, MessageCatalog messages, Logger logger, Links links) {
        this.settings = settings;
        this.modes = modes;
        this.badges = badges;
        this.stats = stats;
        this.profiles = profiles;
        this.commands = commands;
        this.mainThread = mainThread;
        this.messages = messages;
        this.logger = logger;
        this.links = links;
    }

    public record Links(BiConsumer<Player, Consumer<Player>> missions, BiConsumer<Player, Consumer<Player>> cosmetics,
                        BiConsumer<Player, Consumer<Player>> kits) {
    }

    public Localized<MenuSlot> menuItem() {
        return settings.map(DuelsMenuSettings::menuItem);
    }

    public void open(Player player) {
        Language language = messages.language(player);
        DuelsMenuSettings current = settings.in(language);
        DuelsMenuSettings.Main main = current.main();
        DuelStats own = stats.of(player.getUniqueId());
        List<String> top = MenuTexts.top(main.levelsTop(), own, current.familyOrder(), family -> familyName(language, family), badges::of);
        Menu.Builder menu = Menu.builder(main.title()).rows(main.rows());
        Consumer<Player> back = this::open;
        menu.button(main.missions().slot(), main.missions().item(), context -> links.missions().accept(context.player(), back));
        menu.button(main.cosmetics().slot(), main.cosmetics().item(), context -> links.cosmetics().accept(context.player(), back));
        menu.button(main.levels().slot(), main.levels().item().lore(MenuTexts.expand(main.levels().item().lore(), "{top}", top)),
            context -> openLevels(context.player()));
        menu.button(main.kits().slot(), main.kits().item(), context -> links.kits().accept(context.player(), back));
        menu.button(main.preferences().slot(), main.preferences().item(), context -> openPreferences(context.player()));
        menu.build().open(player);
    }

    public void openLevels(Player player) {
        Language language = messages.language(player);
        DuelsMenuSettings current = settings.in(language);
        DuelsMenuSettings.Levels levels = current.levels();
        UUID id = player.getUniqueId();
        DuelStats own = stats.of(id);
        String selected = LevelChat.family(profiles.preferences(id).chatFamily(), own, current.familyOrder()).orElse("");
        Menu.Builder menu = Menu.builder(levels.title()).rows(levels.rows());
        List<String> ranked = MenuTexts.ranked(own, current.familyOrder());
        for (int index = 0; index < ranked.size(); index++) {
            String family = ranked.get(index);
            boolean chosen = family.equals(selected);
            List<String> lore = new ArrayList<>(MenuTexts.levelLore(levels.lore(), own.family(family).xp(), badges::of));
            lore.addAll(chosen ? levels.selected() : levels.select());
            ItemBuilder icon = current.icon(family).name(levels.name().replace("{family}", familyName(language, family))).lore(lore).glow(chosen);
            menu.button(current.familySlots().get(index), icon, context -> {
                if (chosen) {
                    return;
                }
                profiles.updatePreferences(id, preferences -> preferences.withChatFamily(family));
                context.player().sendMessage(messages.get(language, "chat-family-selected", "family", familyName(language, family)));
                openLevels(context.player());
            });
        }
        menu.button(levels.redeem().slot(), levels.redeem().item().lore(MenuTexts.replace(levels.redeem().item().lore(),
            Map.of("{xp}", CreditFormat.format(own.storedXp())))), context -> openRedeem(context.player()));
        menu.button(levels.back().slot(), levels.back().item(), context -> open(context.player()));
        menu.button(levels.list().slot(), levels.list().item());
        menu.build().open(player);
    }

    public void openRedeem(Player player) {
        Language language = messages.language(player);
        DuelsMenuSettings current = settings.in(language);
        DuelsMenuSettings.Redeem redeem = current.redeem();
        DuelStats own = stats.of(player.getUniqueId());
        String stored = CreditFormat.format(own.storedXp());
        Menu.Builder menu = Menu.builder(redeem.title()).rows(redeem.rows());
        List<String> order = current.familyOrder();
        for (int index = 0; index < order.size(); index++) {
            String family = order.get(index);
            List<String> lore = new ArrayList<>(MenuTexts.levelLore(current.levels().lore(), own.family(family).xp(), badges::of));
            lore.addAll(MenuTexts.replace(redeem.click(), Map.of("{xp}", stored)));
            ItemBuilder icon = current.icon(family).name(current.levels().name().replace("{family}", familyName(language, family))).lore(lore);
            menu.button(current.familySlots().get(index), icon, context -> redeem(context.player(), family));
        }
        menu.button(redeem.back().slot(), redeem.back().item(), context -> openLevels(context.player()));
        menu.build().open(player);
    }

    public void openPreferences(Player player) {
        Language language = messages.language(player);
        DuelsMenuSettings.Preferences current = settings.in(language).preferences();
        DuelPreferences own = profiles.preferences(player.getUniqueId());
        Menu.Builder menu = Menu.builder(current.title()).rows(current.rows());
        toggle(menu, current, DuelsMenuSettings.Preferences.SPECTATORS, own.spectators(), preferences -> preferences.withSpectators(!preferences.spectators()));
        toggle(menu, current, DuelsMenuSettings.Preferences.QUICK_PLAY, own.quickPlay(), preferences -> preferences.withQuickPlay(!preferences.quickPlay()));
        toggle(menu, current, DuelsMenuSettings.Preferences.PROJECTILE_TRAILS, own.projectileTrails(),
            preferences -> preferences.withProjectileTrails(!preferences.projectileTrails()));
        DuelsMenuSettings.Ping ping = current.ping();
        ItemBuilder pingIcon = ping.item().lore(MenuTexts.replace(MenuTexts.expand(ping.item().lore(), "{ranges}", MenuTexts.pingRanges(ping, own.pingRange())),
            Map.of("{next}", ping.name(own.nextPingRange()))));
        UnaryOperator<DuelPreferences> nextPing = preferences -> preferences.withPingRange(preferences.nextPingRange());
        menu.button(ping.slot(), pingIcon, context -> change(context.player(), nextPing));
        ItemBuilder pingDye = ping.dye(own.pingRange()).orElseGet(() -> MenuTexts.pingOn(own) ? current.onDye() : current.offDye()).name(pingIcon.name()).lore(pingIcon.lore());
        menu.button(ping.dyeSlot(), pingDye, context -> change(context.player(), nextPing));
        menu.button(current.back().slot(), current.back().item(), context -> open(context.player()));
        menu.build().open(player);
    }

    private void toggle(Menu.Builder menu, DuelsMenuSettings.Preferences current, String id, boolean value, UnaryOperator<DuelPreferences> flip) {
        DuelsMenuSettings.Toggle toggle = current.toggles().get(id);
        if (toggle == null) {
            return;
        }
        ItemBuilder icon = toggle.item().lore(MenuTexts.toggleLore(current, toggle.item().lore(), value));
        ItemBuilder dye = (value ? current.onDye() : current.offDye()).name(icon.name()).lore(icon.lore());
        menu.button(toggle.slot(), icon, context -> change(context.player(), flip));
        menu.button(toggle.dyeSlot(), dye, context -> change(context.player(), flip));
    }

    private void change(Player player, UnaryOperator<DuelPreferences> change) {
        profiles.updatePreferences(player.getUniqueId(), change);
        settings.in(messages.language(player)).preferences().changeSound().ifPresent(sound -> sound.play(player));
        openPreferences(player);
    }

    private void redeem(Player player, String family) {
        UUID id = player.getUniqueId();
        Language language = messages.language(player);
        commands.dispatch(new RedeemStoredXpCommand(id, family)).whenComplete((result, error) -> mainThread.execute(() -> {
            if (error != null) {
                logger.log(Level.WARNING, "Could not redeem the stored Duels XP of " + id, error);
                return;
            }
            if (!(result instanceof Result.Success<Long> success)) {
                player.sendMessage(messages.get(language, "xp-redeem-empty"));
                return;
            }
            player.sendMessage(messages.get(language, "xp-redeemed", "xp", CreditFormat.format(success.value()), "family", familyName(language, family)));
            stats.load(id).whenComplete((loaded, ignored) -> mainThread.execute(() -> {
                if (player.isOnline()) {
                    openLevels(player);
                }
            }));
        }));
    }

    private String familyName(Language language, String family) {
        return modes.in(language).family(family).map(FamilyRules::name).orElse(family);
    }
}
