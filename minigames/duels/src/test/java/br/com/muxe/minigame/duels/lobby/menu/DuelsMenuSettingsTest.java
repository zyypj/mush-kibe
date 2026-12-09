package br.com.muxe.minigame.duels.lobby.menu;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.effect.SoundCue;
import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.duels.DuelsPlugin;
import br.com.muxe.minigame.duels.mode.DuelModes;
import br.com.muxe.minigame.duels.mode.FamilyRules;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.junit.jupiter.api.Test;

class DuelsMenuSettingsTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");
    private static final DuelsMenuSettings SETTINGS = DuelsMenuSettings.from(TEXTS.standard().getConfigurationSection("lobby"));

    @Test
    void theMenuItemIsTheEmeraldInTheThirdSlot() {
        assertThat(SETTINGS.menuItem().slot()).isEqualTo(3);
        assertThat(SETTINGS.menuItem().item().material()).isEqualTo(Material.EMERALD);
        assertThat(SETTINGS.menuItem().item().name()).isEqualTo("§aMenu do Duels");
    }

    @Test
    void theDuelsMenuFollowsTheReferenceSlots() {
        DuelsMenuSettings.Main main = SETTINGS.main();

        assertThat(main.title()).isEqualTo("Menu do Duels");
        assertThat(main.missions().slot()).isEqualTo(9);
        assertThat(main.cosmetics().slot()).isEqualTo(11);
        assertThat(main.levels().slot()).isEqualTo(13);
        assertThat(main.kits().slot()).isEqualTo(15);
        assertThat(main.preferences().slot()).isEqualTo(17);
        assertThat(main.levels().item().lore()).contains("{top}");
    }

    @Test
    void everyFamilyOfTheMenusExistsAndHasAnIcon() {
        DuelModes modes = DuelModes.from(TEXTS.standard());

        assertThat(SETTINGS.familyOrder()).allMatch(family -> modes.family(family).isPresent());
        assertThat(SETTINGS.familyOrder()).allMatch(SETTINGS.familyIcons()::containsKey);
        assertThat(SETTINGS.familyOrder()).hasSize(modes.families().stream().map(FamilyRules::id).filter(id -> !id.equals("sky_wars")).toList().size());
        assertThat(SETTINGS.icon("lava").skullTexture()).isNotBlank();
    }

    @Test
    void thePreferencesHaveTheFourOptionsWithTheirDyes() {
        DuelsMenuSettings.Preferences preferences = SETTINGS.preferences();

        assertThat(preferences.toggles()).containsOnlyKeys("spectators", "quick-play", "projectile-trails");
        assertThat(preferences.toggles().get("spectators").dyeSlot()).isEqualTo(19);
        assertThat(preferences.ping().slot()).isEqualTo(14);
        assertThat(preferences.ping().dyeSlot()).isEqualTo(23);
        assertThat(preferences.onDye().data()).isEqualTo((short) 10);
        assertThat(preferences.offDye().data()).isEqualTo((short) 8);
        assertThat(preferences.back().slot()).isEqualTo(31);
    }

    @Test
    void thePingDyeTakesTheColourOfTheSelectedRange() {
        DuelsMenuSettings.Ping ping = SETTINGS.preferences().ping();

        assertThat(ping.dye(50)).map(ItemBuilder::data).contains((short) 10);
        assertThat(ping.dye(100)).map(ItemBuilder::data).contains((short) 2);
        assertThat(ping.dye(150)).map(ItemBuilder::data).contains((short) 11);
        assertThat(ping.dye(200)).map(ItemBuilder::data).contains((short) 1);
        assertThat(ping.dye(0)).map(ItemBuilder::data).contains((short) 8);
        assertThat(ping.dye(0)).map(ItemBuilder::material).contains(Material.INK_SACK);
    }

    @Test
    void theMenusAreTranslated() {
        DuelsMenuSettings english = DuelsMenuSettings.from(TEXTS.in(Language.ENGLISH).getConfigurationSection("lobby"));

        assertThat(english.main().title()).isEqualTo("Duels Menu");
        assertThat(english.levels().title()).isEqualTo("Duels Levels");
        assertThat(english.preferences().ping().name(0)).isEqualTo("&7Off");
        assertThat(english.preferences().ping().name(50)).isEqualTo("&a±50 ms");
    }

    @Test
    void changingAPreferenceClicks() {
        assertThat(SETTINGS.preferences().changeSound()).contains(new SoundCue(Sound.CLICK, 1f, 1f));
    }
}
