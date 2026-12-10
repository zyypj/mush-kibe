package br.com.muxe.minigame.api.settings;

import br.com.muxe.core.bukkit.effect.SoundCue;
import br.com.muxe.minigame.engine.match.CountdownTitles;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;

public record CountdownStyle(CountdownTitles titles, CountdownTitles subtitles, CountdownPitches pitches, Optional<SoundCue> sound,
                             Optional<SoundCue> startSound) {

    public static Map<String, CountdownStyle> variants(ConfigurationSection section, CountdownStyle standard) {
        Map<String, CountdownStyle> variants = new LinkedHashMap<>();
        if (section == null) {
            return variants;
        }
        for (String id : section.getKeys(false)) {
            ConfigurationSection variant = section.getConfigurationSection(id);
            if (variant == null) {
                continue;
            }
            variants.put(id, new CountdownStyle(
                CountdownTitles.from(variant.getConfigurationSection("titles")),
                CountdownTitles.from(variant.getConfigurationSection("subtitles")),
                CountdownPitches.from(variant.getConfigurationSection("pitches")),
                variant.isConfigurationSection("sound") ? SoundCue.from(variant.getConfigurationSection("sound")) : standard.sound(),
                variant.isConfigurationSection("start-sound") ? SoundCue.from(variant.getConfigurationSection("start-sound")) : standard.startSound()
            ));
        }
        return Map.copyOf(variants);
    }

    public Optional<SoundCue> soundAt(int seconds) {
        return pitches.at(seconds, sound);
    }
}
