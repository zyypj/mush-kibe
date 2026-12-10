package br.com.muxe.core.bukkit.play.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class MenuTargetTest {

    @Test
    void aTargetNamesTheMenuAndOptionallyTheModeItShows() {
        assertThat(MenuTarget.parse("the_bridge")).isEqualTo(new MenuTarget("the_bridge", Optional.empty()));
        assertThat(MenuTarget.parse(" mode:solo ")).isEqualTo(new MenuTarget("mode", Optional.of("solo")));
        assertThat(MenuTarget.parse("mode:")).isEqualTo(new MenuTarget("mode", Optional.empty()));
    }
}
