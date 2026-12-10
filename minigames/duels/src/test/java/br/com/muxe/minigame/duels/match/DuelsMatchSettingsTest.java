package br.com.muxe.minigame.duels.match;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.effect.SoundCue;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.api.settings.MatchSettings;
import br.com.muxe.minigame.api.settings.StartLength;
import br.com.muxe.minigame.duels.DuelsPlugin;
import br.com.muxe.minigame.duels.settings.Objectives;
import org.bukkit.Sound;
import org.junit.jupiter.api.Test;

class DuelsMatchSettingsTest {

    private final LocalizedConfig texts = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");

    @Test
    void theMatchSettingsOfDuelsLoadInEveryLanguage() {
        for (Language language : Language.values()) {
            MatchSettings settings = MatchSettings.from(texts.in(language));

            assertThat(settings.waitingHotbar().menu()).isEmpty();
            assertThat(settings.waitingHotbar().leave().slot()).isEqualTo(8);
            assertThat(settings.lobbyGroup()).isEqualTo("duels-lobby");
        }
    }

    @Test
    void everyDuelStartsFiveSecondsAfterTheRoomFillsWithTheRecordedCountdown() {
        MatchSettings portuguese = MatchSettings.from(texts.in(Language.PORTUGUESE));
        MatchSettings english = MatchSettings.from(texts.in(Language.ENGLISH));

        assertThat(portuguese.startLength()).isEqualTo(new StartLength(5, 5));
        assertThat(portuguese.countdownTitles().at(5)).isEmpty();
        assertThat(portuguese.countdownSubtitles().at(5)).contains("&a5...");
        assertThat(portuguese.countdownSubtitles().at(0)).contains("&a&lVAI!");
        assertThat(english.countdownSubtitles().at(0)).contains("&a&lGO!");
        assertThat(english.countdownSubtitles().at(1)).contains("&a1...");
        assertThat(portuguese.sounds().countdown()).contains(new SoundCue(Sound.NOTE_PLING, 1f, 1f));
        assertThat(portuguese.countdownPitches().at(2, portuguese.sounds().countdown())).contains(new SoundCue(Sound.NOTE_PLING, 1f, 1.6f));
        assertThat(portuguese.sounds().matchStart()).contains(new SoundCue(Sound.LEVEL_UP, 1f, 1f));
    }

    @Test
    void onlySumoHasTheRecordedBoardAndEveryDuelEndsWithTheWinnerInTheChat() {
        MatchSettings portuguese = MatchSettings.from(texts.in(Language.PORTUGUESE));
        MatchSettings english = MatchSettings.from(texts.in(Language.ENGLISH));

        assertThat(portuguese.board().variants()).containsOnlyKeys("sumo");
        assertThat(portuguese.board().variants().get("sumo").title()).isEqualTo("&e&lSUMÔ");
        assertThat(portuguese.board().variants().get("sumo").playing())
            .containsExactly("&8{code}", "", "Tempo: &a{elapsed}", "", "{fighters}", "", "Winstreak: &7{winstreak}", "", "&amuxe.com.br");
        assertThat(english.board().variants().get("sumo").playing()).contains("Time: &a{elapsed}");
        assertThat(portuguese.timings().restartSeconds()).isEqualTo(5);
        assertThat(portuguese.sounds().matchEnd()).contains(new SoundCue(Sound.LEVEL_UP, 1f, 1f));
        assertThat(texts.in(Language.PORTUGUESE).getStringList("messages.result")).containsExactly("{winners} &evenceu.");
        assertThat(texts.in(Language.PORTUGUESE).getString("messages.end-subtitle")).isEqualTo("{winners}&e venceu!");
        assertThat(texts.in(Language.PORTUGUESE).getString("messages.kill")).isEqualTo("{victim} &emorreu para {killer}&e.");
        assertThat(texts.in(Language.PORTUGUESE).getString("end-titles.defeat.accent")).isEqualTo("&4");
        assertThat(Objectives.from(texts.in(Language.PORTUGUESE).getConfigurationSection("scoreboard.objectives")).fighter()).isEqualTo("{player}: &7{ping}ms");
    }
}
