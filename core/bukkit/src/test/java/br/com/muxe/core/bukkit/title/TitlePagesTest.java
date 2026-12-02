package br.com.muxe.core.bukkit.title;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.collectible.CollectiblesPages;
import br.com.muxe.core.bukkit.collectible.CollectiblesSettings;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

class TitlePagesTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(TitlePagesTest.class, "config.yml");
    private static final TitleSettings PORTUGUESE = TitleSettings.from(TEXTS.in(Language.PORTUGUESE));
    private static final TitleSettings ENGLISH = TitleSettings.from(TEXTS.in(Language.ENGLISH));
    private static final TitleValues TADEU = new TitleValues(OptionalInt.of(19), Optional.empty(), Duration.ofHours(870).plusMinutes(20), Optional.of(2021),
        Optional.of("&6&l℧"));

    @Test
    void theGeneralTitlesShowTheRecordedPreviewsAndWhoIncludesThem() {
        TitlePages.Viewer ultraPlus = new TitlePages.Viewer("tadeu", title -> true, Optional.empty(), true, TADEU);
        TitleCategory general = PORTUGUESE.category("geral").orElseThrow();

        List<TitlePages.Shown> page = TitlePages.category(PORTUGUESE, general, 0, ultraPlus, true);

        assertThat(TitlePages.pageTitle(PORTUGUESE, general, 0)).isEqualTo("Títulos: Geral (1/1)");
        assertThat(at(page, 10).icon().name()).isEqualTo("§aPing");
        assertThat(at(page, 10).icon().lore()).containsExactly(" ", "§7Prévia:", "§f§ePing: §a§a19ms", " ", "§7Incluso no §d§lULTRA§6+", " ",
            "§eBotão esquerdo: §fSelecionar");
        assertThat(at(page, 11).icon().lore().get(2)).isEqualTo("§f§eMembro de §7...");
        assertThat(at(page, 12).icon().lore().get(2)).isEqualTo("§f§eTempo jogado: §b870 horas");
        assertThat(at(page, 13).icon().lore().get(2)).isEqualTo("§f§eDesde §b2021");
        assertThat(at(page, 14).icon().name()).isEqualTo("§aSua medalha");
        assertThat(at(page, 14).icon().lore().get(2)).isEqualTo("§f§6§l℧");
        assertThat(at(page, 15).icon().name()).isEqualTo("§aNyan Cat");
        assertThat(at(page, 39).icon().lore()).containsExactly("§7Para Títulos");
        assertThat(at(page, 44).icon().name()).isEqualTo("§aVer próprio título");
        assertThat(at(page, 44).icon().lore()).containsExactly("§7Veja o seu título em", "§7cima de sua cabeça.", " ", "§eClique para desativar.");
    }

    @Test
    void theChosenTitleGlowsAndATitleNotOwnedIsLocked() {
        TitlePages.Viewer member = new TitlePages.Viewer("tadeu", title -> title.id().equals("ping"), Optional.of("ping"), false, TADEU);
        TitleCategory general = PORTUGUESE.category("geral").orElseThrow();

        List<TitlePages.Shown> page = TitlePages.category(PORTUGUESE, general, 0, member, false);

        assertThat(at(page, 10).icon().lore()).endsWith("§aSelecionado.");
        assertThat(at(page, 10).icon().isGlowing()).isTrue();
        assertThat(at(page, 11).icon().lore()).endsWith("§cBloqueado.");
        assertThat(at(page, 11).click()).isEqualTo(TitlePages.Click.LOCKED);
        assertThat(at(page, 44).icon().material()).isEqualTo(Material.INK_SACK);
        assertThat(at(page, 44).icon().lore()).endsWith("§eClique para ativar.");
        assertThat(page).noneMatch(shown -> shown.slot() == 39 || shown.slot() == 18 || shown.slot() == 26);
    }

    @Test
    void theTitlesMenuCountsEachCategoryAndTheCosmeticsMenuSumsThemUp() {
        TitlePages.Viewer member = new TitlePages.Viewer("tadeu", title -> title.id().equals("ping"), Optional.of("ping"), true, TADEU);
        CollectiblesSettings collectibles = CollectiblesSettings.from(TEXTS.in(Language.PORTUGUESE).getConfigurationSection(CollectiblesSettings.SECTION));

        List<TitlePages.Shown> main = TitlePages.main(PORTUGUESE, member, true);
        List<CollectiblesPages.Shown> cosmetics = CollectiblesPages.page(collectibles,
            new CollectiblesPages.TitleSummary(TitlePages.Counts.of(PORTUGUESE.all(), title -> title.id().equals("ping")), Optional.of("Ping")));

        assertThat(at(main, 10).icon().name()).isEqualTo("§aGeral");
        assertThat(at(main, 10).icon().lore()).containsExactly("§81/6 (16%)", " ", "§eClique para ver mais.");
        assertThat(at(main, 39).icon().lore()).containsExactly("§7Para Cosméticos");
        assertThat(collectibles.title()).isEqualTo("Cosméticos");
        CollectiblesPages.Shown titles = cosmetics.stream().filter(shown -> shown.slot() == 30).findFirst().orElseThrow();
        assertThat(titles.icon().lore()).containsExactly("§81/6 (16%)", " ", "§7Um título que aparece", "§7em cima de você.", " ", "§7Selecionado: §aPing", " ",
            "§eClique para ver mais.");
        assertThat(titles.opens()).contains(CollectiblesSettings.TITLES);
        assertThat(cosmetics).extracting(CollectiblesPages.Shown::slot).containsExactly(11, 13, 15, 28, 30, 32, 34);
        assertThat(cosmetics.stream().filter(shown -> shown.slot() == 11).findFirst().orElseThrow().opens()).isEmpty();
    }

    @Test
    void theEnglishMenusAndTitlesAreTranslated() {
        TitlePages.Viewer member = new TitlePages.Viewer("tadeu", title -> true, Optional.empty(), true, TADEU);
        TitleCategory general = ENGLISH.category("geral").orElseThrow();

        List<TitlePages.Shown> page = TitlePages.category(ENGLISH, general, 0, member, true);

        assertThat(TitlePages.pageTitle(ENGLISH, general, 0)).isEqualTo("Titles: General (1/1)");
        assertThat(at(page, 12).icon().lore()).contains("§f§eTime played: §b870 hours", "§7Included in §d§lULTRA§6+", "§eLeft click: §fSelect");
    }

    private static TitlePages.Shown at(List<TitlePages.Shown> page, int slot) {
        return page.stream().filter(shown -> shown.slot() == slot).findFirst().orElseThrow(() -> new AssertionError("Nothing at slot " + slot));
    }
}
