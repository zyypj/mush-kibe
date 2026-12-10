package br.com.muxe.minigame.api.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class StartLengthTest {

    @Test
    void withoutTheKeysTheCountdownIsThirtyAndTenWhenFull() {
        assertThat(StartLength.from(null)).isEqualTo(new StartLength(30, 10));
        assertThat(StartLength.from(new YamlConfiguration())).isEqualTo(new StartLength(30, 10));
    }

    @Test
    void aShortCountdownIsAlsoTheLengthOfAFullRoom() {
        YamlConfiguration section = new YamlConfiguration();
        section.set("seconds", 5);

        assertThat(StartLength.from(section)).isEqualTo(new StartLength(5, 5));
    }

    @Test
    void readsBothLengths() {
        YamlConfiguration section = new YamlConfiguration();
        section.set("seconds", 20);
        section.set("full-seconds", 8);

        assertThat(StartLength.from(section)).isEqualTo(new StartLength(20, 8));
    }

    @Test
    void refusesAFullRoomLongerThanTheCountdown() {
        assertThatThrownBy(() -> new StartLength(5, 10)).isInstanceOf(IllegalArgumentException.class);
    }
}
