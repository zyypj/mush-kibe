package br.com.muxe.minigame.duels.settings;

import br.com.muxe.core.bukkit.effect.SoundCue;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public record DuelSounds(Optional<SoundCue> kill, Optional<SoundCue> goal, Optional<SoundCue> bedDestroyed, Optional<SoundCue> bedLost,
                         Optional<SoundCue> cageOpen, Optional<SoundCue> cageCountdown, Optional<SoundCue> arrowBack,
                         Optional<SoundCue> blockBack, Optional<SoundCue> bonusItem, Optional<SoundCue> specialItem,
                         Optional<SoundCue> goldHeld, Optional<SoundCue> jackhammer) {

    public static DuelSounds from(ConfigurationSection section) {
        if (section == null) {
            return new DuelSounds(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        }
        return new DuelSounds(
            SoundCue.from(section.getConfigurationSection("kill")),
            SoundCue.from(section.getConfigurationSection("goal")),
            SoundCue.from(section.getConfigurationSection("bed-destroyed")),
            SoundCue.from(section.getConfigurationSection("bed-lost")),
            SoundCue.from(section.getConfigurationSection("cage-open")),
            SoundCue.from(section.getConfigurationSection("cage-countdown")),
            SoundCue.from(section.getConfigurationSection("arrow-back")),
            SoundCue.from(section.getConfigurationSection("block-back")),
            SoundCue.from(section.getConfigurationSection("bonus-item")),
            SoundCue.from(section.getConfigurationSection("special-item")),
            SoundCue.from(section.getConfigurationSection("gold-held")),
            SoundCue.from(section.getConfigurationSection("jackhammer"))
        );
    }

    public static void play(Optional<SoundCue> sound, Player player) {
        sound.ifPresent(cue -> cue.play(player));
    }
}
