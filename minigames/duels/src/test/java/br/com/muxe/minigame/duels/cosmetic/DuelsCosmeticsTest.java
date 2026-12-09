package br.com.muxe.minigame.duels.cosmetic;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.api.cosmetic.catalog.CosmeticKind;
import br.com.muxe.minigame.api.cosmetic.menu.CosmeticMenuSettings;
import br.com.muxe.minigame.duels.DuelsPlugin;
import org.junit.jupiter.api.Test;

class DuelsCosmeticsTest {

    private final LocalizedConfig texts = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");

    @Test
    void theCosmeticsMenuHasTheKillVictoryAndTrailButtonsAndGoesBackToTheDuelsMenu() {
        CosmeticMenuSettings settings = DuelsCosmetics.menuSettings(texts.in(Language.PORTUGUESE).getConfigurationSection("cosmetics.menus"));

        assertThat(settings.categoriesTitle()).isEqualTo("Cosméticos do Duels");
        assertThat(settings.categoriesRows()).isEqualTo(4);
        assertThat(settings.categories()).containsOnlyKeys(DuelsCosmetics.MENU_KEYS);
        assertThat(settings.category(CosmeticKind.FINAL_KILL.key()).button().slot()).isEqualTo(11);
        assertThat(settings.category(CosmeticKind.VICTORY_EFFECT.key()).button().slot()).isEqualTo(13);
        assertThat(settings.category(CosmeticKind.PROJECTILE_TRAIL.key()).button().slot()).isEqualTo(15);
        assertThat(settings.categoriesBack().slot()).isEqualTo(30);
        assertThat(settings.soon()).isEmpty();
        assertThat(settings.teamColor()).isEmpty();
    }

    @Test
    void eachListKeepsTheBaseLayoutWithItsOwnTitle() {
        CosmeticMenuSettings settings = DuelsCosmetics.menuSettings(texts.in(Language.ENGLISH).getConfigurationSection("cosmetics.menus"));

        assertThat(settings.category(CosmeticKind.FINAL_KILL.key()).list().title()).isEqualTo("Kill Effect ({page}/{pages})");
        assertThat(settings.category(CosmeticKind.VICTORY_EFFECT.key()).list().title()).isEqualTo("Victory Effect ({page}/{pages})");
        assertThat(settings.category(CosmeticKind.PROJECTILE_TRAIL.key()).list().title()).isEqualTo("Projectile Trails ({page}/{pages})");
        assertThat(settings.category(CosmeticKind.PROJECTILE_TRAIL.key()).list().slots())
            .isEqualTo(settings.category(CosmeticKind.FINAL_KILL.key()).list().slots());
    }
}
