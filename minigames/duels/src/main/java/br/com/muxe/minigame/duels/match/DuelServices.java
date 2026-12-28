package br.com.muxe.minigame.duels.match;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.mission.config.MissionConfig;
import br.com.muxe.core.bukkit.stats.LevelBadges;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.minigame.duels.kit.ArenaItems;
import br.com.muxe.minigame.duels.kit.Kits;
import br.com.muxe.minigame.duels.mode.DuelModes;
import br.com.muxe.minigame.duels.profile.PlayerProfiles;
import br.com.muxe.minigame.duels.settings.DuelSettings;
import br.com.muxe.minigame.duels.settings.Objectives;
import java.util.OptionalInt;
import java.util.function.Function;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public record DuelServices(
    JavaPlugin plugin,
    MuxeCore core,
    DuelModes modes,
    Localized<DuelModes> names,
    Kits kits,
    MessageCatalog messages,
    Localized<Objectives> objectives,
    DuelSettings settings,
    Localized<ArenaItems> arenaItems,
    PlayerProfiles profiles,
    LevelBadges badges,
    Localized<MissionConfig> missions,
    Function<Player, OptionalInt> pings
) {
}
