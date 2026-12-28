package br.com.muxe.core.bukkit.effect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ParticleColorTest {

    @Test
    void aColourMayComeFromAnRgbNumber() {
        assertThat(ParticleColor.ofRgb(0xFF0004)).isEqualTo(new ParticleColor(255, 0, 4));
        assertThat(ParticleColor.ofRgb(0xFFFFFF)).isEqualTo(ParticleColor.WHITE);
    }

    @Test
    void channelsOutsideTheRangeAreRefused() {
        assertThatThrownBy(() -> new ParticleColor(256, 0, 0)).isInstanceOf(IllegalArgumentException.class);
    }
}
