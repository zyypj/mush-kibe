package br.com.muxe.core.bukkit.play.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class ArrivalTest {

    @Test
    void anArrivalSurvivesTheStore() {
        Arrival editKit = new Arrival("duels", "edit-kit", "the_bridge", "the_bridge", Optional.empty());
        Arrival withMode = new Arrival("bedwars", "train", "", "mode", Optional.of("solo"));

        assertThat(Arrival.decode(editKit.encode())).contains(editKit);
        assertThat(Arrival.decode(withMode.encode())).contains(withMode);
    }

    @Test
    void brokenValuesAreIgnored() {
        assertThat(Arrival.decode("")).isEmpty();
        assertThat(Arrival.decode("duels\nedit-kit")).isEmpty();
        assertThat(Arrival.decode("\nedit-kit\n\n\n")).isEmpty();
        assertThatThrownBy(() -> new Arrival("duels", "edit\nkit", "", "", Optional.empty())).isInstanceOf(IllegalArgumentException.class);
    }
}
