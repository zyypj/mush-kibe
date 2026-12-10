package br.com.muxe.minigame.api.settings;

import br.com.muxe.core.bukkit.effect.SoundCue;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.bukkit.configuration.ConfigurationSection;

public record CountdownPitches(Map<Integer, Float> pitches) {

    public static final CountdownPitches NONE = new CountdownPitches(Map.of());

    public CountdownPitches {
        pitches = Map.copyOf(pitches);
    }

    public static CountdownPitches from(ConfigurationSection section) {
        if (section == null) {
            return NONE;
        }
        Map<Integer, Float> pitches = new TreeMap<>();
        for (String key : section.getKeys(false)) {
            try {
                pitches.put(Integer.parseInt(key), (float) section.getDouble(key));
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Countdown pitch keys must be seconds, got: " + key, exception);
            }
        }
        return new CountdownPitches(pitches);
    }

    public Optional<SoundCue> at(int seconds, Optional<SoundCue> sound) {
        Float pitch = pitches.get(seconds);
        return pitch == null ? sound : sound.map(cue -> new SoundCue(cue.sound(), cue.volume(), pitch));
    }
}
