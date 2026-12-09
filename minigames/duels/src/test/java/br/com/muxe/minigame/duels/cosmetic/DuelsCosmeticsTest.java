package br.com.muxe.minigame.duels.cosmetic;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.api.cosmetic.animation.SceneAnimations;
import br.com.muxe.minigame.api.cosmetic.catalog.Availability;
import br.com.muxe.minigame.api.cosmetic.catalog.Cosmetic;
import br.com.muxe.minigame.api.cosmetic.catalog.CosmeticCatalog;
import br.com.muxe.minigame.api.cosmetic.catalog.CosmeticDefaults;
import br.com.muxe.minigame.api.cosmetic.catalog.CosmeticKind;
import br.com.muxe.minigame.api.cosmetic.menu.CosmeticMenuSettings;
import br.com.muxe.minigame.duels.DuelsPlugin;
import java.util.function.Predicate;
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

    @Test
    void theExplosionKillIsFreeInDuelsAndEveryKillPlays() {
        SceneAnimations kills = SceneAnimations.finalKills();
        CosmeticCatalog catalog = catalog(Language.PORTUGUESE, CosmeticKind.FINAL_KILL, id -> kills.find(id).isPresent());

        Cosmetic explosion = catalog.find("explosao").orElseThrow();
        assertThat(explosion.name()).isEqualTo("Explosão");
        assertThat(explosion.availability()).isEqualTo(Availability.DEFAULT);
        assertThat(explosion.description()).containsExactly("&7Boom!");
        assertThat(catalog.all()).allMatch(Cosmetic::animated);
        assertThat(catalog(Language.ENGLISH, CosmeticKind.FINAL_KILL, id -> true).find("explosao").orElseThrow().name()).isEqualTo("Explosion");
    }

    @Test
    void theSkullAndRainyVictoriesCostLessInDuelsThanTheirStars() {
        CosmeticCatalog catalog = catalog(Language.PORTUGUESE, CosmeticKind.VICTORY_EFFECT, id -> true);

        assertThat(catalog.price(catalog.find("caveira").orElseThrow())).isEqualTo(350);
        assertThat(catalog.price(catalog.find("chuvoso").orElseThrow())).isEqualTo(350);
        assertThat(catalog.price(catalog.find("bigorna").orElseThrow())).isEqualTo(500);
        assertThat(catalog.price(catalog.find("celestial").orElseThrow())).isEqualTo(500);
    }

    private CosmeticCatalog catalog(Language language, CosmeticKind kind, Predicate<String> animated) {
        return CosmeticDefaults.load(language).catalog("duels", kind, texts.in(language).getConfigurationSection("cosmetics"), animated);
    }
}
