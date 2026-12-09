package br.com.muxe.minigame.duels.lobby.mission;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.bukkit.menu.Menu;
import br.com.muxe.core.bukkit.mission.menu.MissionMenus;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.minigame.duels.lobby.menu.DuelsMenuSettings;
import br.com.muxe.minigame.duels.mode.DuelModes;
import br.com.muxe.minigame.duels.mode.FamilyRules;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import br.com.muxe.minigame.duels.profile.PlayerProfiles;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.entity.Player;

public final class DuelsMissionMenus {

    private final MissionMenus missions;
    private final Localized<MissionFilterSettings> filters;
    private final Localized<DuelsMenuSettings> menus;
    private final Localized<DuelModes> modes;
    private final PlayerProfiles profiles;
    private final MessageCatalog messages;

    public DuelsMissionMenus(MissionMenus missions, Localized<MissionFilterSettings> filters, Localized<DuelsMenuSettings> menus, Localized<DuelModes> modes,
                             PlayerProfiles profiles, MessageCatalog messages) {
        this.missions = missions;
        this.filters = filters;
        this.menus = menus;
        this.modes = modes;
        this.profiles = profiles;
        this.messages = messages;
    }

    public void open(Player player, Optional<Consumer<Player>> back) {
        missions.open(player, back, (viewer, builder) -> {
            Language language = messages.language(viewer);
            MissionFilterSettings filter = filters.in(language);
            String selected = filter.selectedText(profiles.preferences(viewer.getUniqueId()).missionModes(), family -> name(language, family));
            ItemBuilder button = filter.button().item();
            builder.button(filter.button().slot(), button.lore(button.lore().stream().map(line -> line.replace("{selected}", selected)).toList()),
                context -> openFilter(context.player(), back));
        });
    }

    public void openFilter(Player player, Optional<Consumer<Player>> back) {
        Language language = messages.language(player);
        MissionFilterSettings filter = filters.in(language);
        DuelsMenuSettings settings = menus.in(language);
        DuelPreferences preferences = profiles.preferences(player.getUniqueId());
        Menu.Builder menu = Menu.builder(filter.title()).rows(filter.rows());
        List<String> order = settings.familyOrder();
        for (int index = 0; index < order.size() && index < settings.familySlots().size(); index++) {
            String family = order.get(index);
            boolean chosen = preferences.missionModes().contains(family);
            menu.button(settings.familySlots().get(index), settings.icon(family).name(filter.name().replace("{family}", name(language, family)))
                .lore(chosen ? filter.remove() : filter.add()).glow(chosen), context -> {
                    profiles.updatePreferences(context.player().getUniqueId(), current -> current.toggleMissionMode(family));
                    openFilter(context.player(), back);
                });
        }
        menu.button(filter.back().slot(), filter.back().item(), context -> open(context.player(), back));
        menu.build().open(player);
    }

    private String name(Language language, String family) {
        return modes.in(language).family(family).map(FamilyRules::name).orElse(family);
    }
}
