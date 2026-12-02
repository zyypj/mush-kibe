package br.com.muxe.core.bukkit.title;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class TitleTextTest {

    private static final TitleSettings SETTINGS = TitleSettings.from(LocalizedConfig.bundled(TitleTextTest.class, "config.yml").in(Language.PORTUGUESE));

    @Test
    void textTitlesFillTheirValuesAndColourThePing() {
        TitleValues slow = new TitleValues(OptionalInt.of(420), Optional.empty(), Duration.ofMinutes(75), Optional.of(2021), Optional.empty());

        assertThat(lines("ping", slow)).containsExactly("&ePing: &a&c420ms");
        assertThat(lines("ping", new TitleValues(OptionalInt.of(19), Optional.empty(), Duration.ZERO, Optional.empty(), Optional.empty())))
            .containsExactly("&ePing: &a&a19ms");
        assertThat(lines("tempo-jogado", slow)).containsExactly("&eTempo jogado: &b1 hora");
        assertThat(lines("desde", slow)).containsExactly("&eDesde &b2021");
        assertThat(lines("clan", slow)).containsExactly("&eMembro de &7...");
    }

    @Test
    void theMedalTitleShowsNothingAboveAPlayerWithoutAMedal() {
        TitleValues none = TitleValues.EMPTY;
        TitleValues medal = new TitleValues(OptionalInt.empty(), Optional.empty(), Duration.ZERO, Optional.empty(), Optional.of("&6&l℧"));

        assertThat(lines("medalha", none)).isEmpty();
        assertThat(TitleText.preview(SETTINGS.title("medalha").orElseThrow(), none, SETTINGS.formats())).isEqualTo("&7...");
        assertThat(lines("medalha", medal)).containsExactly("&6&l℧");
    }

    @Test
    void theNyanCatIsOneColumnOfFullRowsThatChangesEveryFourTicks() {
        TitleDefinition nyan = SETTINGS.title("nyan-cat").orElseThrow();

        assertThat(nyan.frames()).hasSize(4);
        assertThat(nyan.frames()).allSatisfy(frame -> {
            assertThat(frame).hasSize(21);
            assertThat(frame).allSatisfy(row -> assertThat(row.replaceAll("&.", "")).hasSize(34));
        });
        assertThat(nyan.height()).isEqualTo(2.34375);
        assertThat(nyan.spacing()).isEqualTo(0.2296875);
        assertThat(TitleText.lines(nyan, TitleValues.EMPTY, SETTINGS.formats(), 3)).isEqualTo(nyan.frames().get(0));
        assertThat(TitleText.lines(nyan, TitleValues.EMPTY, SETTINGS.formats(), 4)).isEqualTo(nyan.frames().get(1));
        assertThat(TitleText.lines(nyan, TitleValues.EMPTY, SETTINGS.formats(), 16)).isEqualTo(nyan.frames().get(0));
        assertThat(TitleText.preview(nyan, TitleValues.EMPTY, SETTINGS.formats())).isEqualTo("&dNyan Cat &7(animado)");
    }

    @Test
    void theLinesSentAboveTheHeadCarryRealColoursInsteadOfTheConfigCodes() {
        TitleDefinition nyan = SETTINGS.title("nyan-cat").orElseThrow();
        TitleValues values = new TitleValues(OptionalInt.of(19), Optional.empty(), Duration.ZERO, Optional.empty(), Optional.empty());

        assertThat(TitleText.shown(nyan, values, SETTINGS.formats(), 0)).allSatisfy(row -> assertThat(row).doesNotContain("&").startsWith("§"));
        assertThat(TitleText.shown(SETTINGS.title("ping").orElseThrow(), values, SETTINGS.formats(), 0)).containsExactly("§ePing: §a§a19ms");
    }

    @Test
    void ultraPlusIncludesTheTitlesAndTheAllPermissionIncludesEverything() {
        assertThat(TitleAccess.ULTRA_PLUS.grants("muxe.cosmetic.ultraplus"::equals)).isTrue();
        assertThat(TitleAccess.ULTRA_PLUS.grants(TitleAccess.ALL_PERMISSION::equals)).isTrue();
        assertThat(TitleAccess.ULTRA_PLUS.grants("muxe.cosmetic.ultra"::equals)).isFalse();
        assertThat(TitleAccess.EVERYONE.grants(permission -> false)).isTrue();
        assertThat(TitleAccess.parse("ultra-plus")).isEqualTo(TitleAccess.ULTRA_PLUS);
    }

    private static List<String> lines(String id, TitleValues values) {
        return TitleText.lines(SETTINGS.title(id).orElseThrow(), values, SETTINGS.formats(), 0);
    }
}
