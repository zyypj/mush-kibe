package br.com.muxe.minigame.api.settings;

import br.com.muxe.core.bukkit.config.DefaultedSections;
import br.com.muxe.minigame.engine.match.CountdownTitles;
import br.com.muxe.minigame.engine.mode.GameMode;
import br.com.muxe.minigame.engine.mode.ModeNames;
import java.util.Map;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;

public record MatchSettings(
    String lobbyGroup,
    String defaultMode,
    Timings timings,
    CountdownTitles countdownTitles,
    CountdownTitles countdownSubtitles,
    CountdownPitches countdownPitches,
    StartLength startLength,
    BoardSettings board,
    WaitingHotbar waitingHotbar,
    SpectatorHotbar spectatorHotbar,
    Teleporter teleporter,
    MatchSounds sounds,
    KnockbackChoice knockback,
    Map<String, String> modeNames,
    Map<String, CountdownStyle> countdownVariants,
    Map<String, StartLength> modeStartLengths
) {

    public MatchSettings {
        modeNames = Map.copyOf(modeNames);
        countdownVariants = Map.copyOf(countdownVariants);
        modeStartLengths = Map.copyOf(modeStartLengths);
    }

    public static MatchSettings from(ConfigurationSection config) {
        CountdownTitles titles = CountdownTitles.from(config.getConfigurationSection("countdown.titles"));
        CountdownTitles subtitles = CountdownTitles.from(config.getConfigurationSection("countdown.subtitles"));
        CountdownPitches pitches = CountdownPitches.from(config.getConfigurationSection("countdown.pitches"));
        MatchSounds sounds = MatchSounds.from(config.getConfigurationSection("sounds"));
        CountdownStyle standard = new CountdownStyle(titles, subtitles, pitches, sounds.countdown(), sounds.matchStart());
        return new MatchSettings(
            config.getString("lobby-group", "lobby"),
            config.getString("default-mode", "solo"),
            Timings.from(config.getConfigurationSection("timings")),
            titles,
            subtitles,
            pitches,
            StartLength.from(config.getConfigurationSection("countdown")),
            BoardSettings.from(config.getConfigurationSection("scoreboard")),
            WaitingHotbar.from(config.getConfigurationSection("hotbar.waiting")),
            SpectatorHotbar.from(config.getConfigurationSection("hotbar.spectator")),
            Teleporter.from(config.getConfigurationSection("hotbar.teleporter")),
            sounds,
            KnockbackChoice.from(DefaultedSections.of(config, "knockback")),
            ModeNames.read(config.getConfigurationSection(ModeNames.MODES)),
            CountdownStyle.variants(config.getConfigurationSection("countdown.variants"), standard),
            StartLength.modes(config.getConfigurationSection("countdown.modes"))
        );
    }

    public CountdownStyle countdown(Optional<String> variant) {
        return variant.map(countdownVariants::get)
            .orElseGet(() -> new CountdownStyle(countdownTitles, countdownSubtitles, countdownPitches, sounds.countdown(), sounds.matchStart()));
    }

    public StartLength startLength(GameMode mode) {
        return modeStartLengths.getOrDefault(mode.id(), startLength);
    }

    public String modeName(GameMode mode) {
        return modeNames.getOrDefault(mode.id(), mode.displayName());
    }
}
