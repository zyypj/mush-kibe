package br.com.muxe.minigame.duels.match;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.effect.SoundCue;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.api.settings.CountdownStyle;
import br.com.muxe.minigame.api.settings.MatchSettings;
import br.com.muxe.minigame.api.settings.StartLength;
import br.com.muxe.minigame.duels.DuelsPlugin;
import br.com.muxe.minigame.duels.settings.DuelSettings;
import br.com.muxe.minigame.duels.settings.DuelSounds;
import br.com.muxe.minigame.duels.settings.Objectives;
import br.com.muxe.minigame.engine.mode.GameMode;
import java.util.Optional;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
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
    void theEndOfAMatchSaysTheXpTheLevelBarAndTheMissionsAsRecorded() {
        ConfigurationSection root = texts.standard();

        assertThat(root.getString("messages.xp-win")).isEqualTo("&b+{xp} XP (Vitória)");
        assertThat(root.getString("messages.level-progress")).isEqualTo("{level} &f[{bar}&f] {next}&7 ({into}/{needed})");
        assertThat(root.getBoolean("missions.summary.spaced")).isTrue();
        assertThat(root.getString("missions.summary.border")).isEqualTo("&a" + "-".repeat(38));
        assertThat(root.getString("missions.summary.headers.DAILY")).isEqualTo("&a&lMISSÕES DIÁRIAS");
    }

    @Test
    void theBridgeHasItsOwnRecordedCountdownBoardAndGoalMessages() {
        MatchSettings portuguese = MatchSettings.from(texts.in(Language.PORTUGUESE));
        MatchSettings english = MatchSettings.from(texts.in(Language.ENGLISH));
        CountdownStyle bridge = portuguese.countdown(Optional.of("the_bridge"));

        assertThat(bridge.titles().at(1)).contains("&c1");
        assertThat(bridge.titles().at(5)).contains("&c5");
        assertThat(bridge.subtitles().at(0)).isEmpty();
        assertThat(bridge.sound()).contains(new SoundCue(Sound.CLICK, 1f, 1f));
        assertThat(bridge.startSound()).contains(new SoundCue(Sound.NOTE_PLING, 1f, 1f));
        assertThat(english.countdown(Optional.of("the_bridge")).titles().at(3)).contains("&c3");
        assertThat(portuguese.countdown(Optional.of("sumo")).subtitles().at(0)).contains("&a&lVAI!");
        assertThat(portuguese.board().variants().get("the_bridge").title()).isEqualTo("&e&lTHE BRIDGE");
        assertThat(portuguese.board().variants().get("the_bridge").playing()).containsExactly("&8{code}", "", "Tempo restante: &a{time-left}", "",
            "{goal-dots}", "", "Kills: &a{kills}", "Pontos: &a{goals}", "", "Modo: &a{teams-format}", "", "&amuxe.com.br");
        assertThat(english.board().variants().get("the_bridge").playing()).contains("Time left: &a{time-left}", "Mode: &a{teams-format}");
        assertThat(Objectives.from(texts.in(Language.PORTUGUESE).getConfigurationSection("scoreboard.objectives")).goalDots())
            .isEqualTo("{color}[{letter}] &r{color}{filled}&7{empty}");

        ConfigurationSection messages = texts.in(Language.PORTUGUESE).getConfigurationSection("messages");
        assertThat(messages.getString("countdown-one-the_bridge")).isEqualTo("&eO jogo inicia em &c1 &esegundo&e!");
        assertThat(messages.getString("match-started-the_bridge")).isEmpty();
        assertThat(messages.getStringList("goal-scored")).hasSize(6)
            .contains("<center>{player} &7(&a{health}&c❤&7) &emarcou! &7(&6{goal}º Ponto&7)", "<center>{score}");
        assertThat(messages.getStringList("goal-final")).contains("<center>{team-color}&l{team} GANHOU!");
        assertThat(messages.getString("cage-opens")).isEqualTo("&7Cabines abrem em &a{seconds}s&7...");
        assertThat(messages.getStringList("goal-hologram-own")).containsExactly("{team-color}&lSeu Objetivo", "&7&oDefenda!");
        assertThat(messages.getStringList("goal-hologram-enemy")).containsExactly("{team-color}&lObjetivo {team}", "&e&oPule para marcar!");
        assertThat(messages.contains("own-goal")).isFalse();
        assertThat(texts.in(Language.ENGLISH).getString("messages.winner-title")).isEqualTo("{team-color}&l{team} WINS!");

        DuelSounds sounds = DuelSettings.from(texts.standard()).sounds();
        assertThat(sounds.cageCountdown()).contains(new SoundCue(Sound.CLICK, 1f, 1f));
        assertThat(sounds.cageOpen()).contains(new SoundCue(Sound.ORB_PICKUP, 1f, 1f));
        assertThat(sounds.goal()).contains(new SoundCue(Sound.FIREWORK_LAUNCH, 1f, 1f));
        assertThat(sounds.arrowBack()).contains(new SoundCue(Sound.CHICKEN_EGG_POP, 1f, 1f));
    }

    @Test
    void pearlFightHasTheRecordedBoardVoidMessagesAndReturnSound() {
        MatchSettings portuguese = MatchSettings.from(texts.in(Language.PORTUGUESE));
        ConfigurationSection messages = texts.in(Language.PORTUGUESE).getConfigurationSection("messages");

        assertThat(portuguese.board().variants().get("pearl_fight").title()).isEqualTo("&b&lPEARL FIGHT");
        assertThat(portuguese.board().variants().get("pearl_fight").playing())
            .containsExactly("&8{code}", "", "{life-hearts}", "", "Winstreak: &a{winstreak}", "", "&amuxe.com.br");
        assertThat(Objectives.from(texts.in(Language.PORTUGUESE).getConfigurationSection("scoreboard.objectives")).lifeHearts())
            .isEqualTo("{player}: &4{filled}&7{empty}");
        assertThat(messages.getString("kill-pearl_fight")).isEqualTo("{victim} &efoi jogado no void por {killer}&e.");
        assertThat(messages.getString("final-kill-pearl_fight")).isEqualTo("{victim} &efoi jogado no void por {killer}&e. &b&lKILL FINAL!");
        assertThat(texts.in(Language.ENGLISH).getString("messages.kill-pearl_fight")).isEqualTo("{victim} &ewas knocked into the void by {killer}&e.");
        assertThat(DuelSettings.from(texts.standard()).sounds().blockBack()).contains(new SoundCue(Sound.ITEM_PICKUP, 1f, 1.5f));
    }

    @Test
    void blockFightHasTheRecordedBoardActionBarAndRespawnTitles() {
        MatchSettings portuguese = MatchSettings.from(texts.in(Language.PORTUGUESE));
        ConfigurationSection messages = texts.in(Language.PORTUGUESE).getConfigurationSection("messages");
        ConfigurationSection english = texts.in(Language.ENGLISH).getConfigurationSection("messages");

        assertThat(portuguese.board().variants().get("block_fight").title()).isEqualTo("&b&lBLOCK FIGHT");
        assertThat(portuguese.board().variants().get("block_fight").playing())
            .containsExactly("&8{code}", "", "Modo: &a{teams-format}", "Tempo: &a{elapsed}", "", "Vida:", "{points-left}", "", "Winstreak: &7{winstreak}", "", "&amuxe.com.br");
        assertThat(Objectives.from(texts.in(Language.PORTUGUESE).getConfigurationSection("scoreboard.objectives")).pointsLeft())
            .isEqualTo(" {player}: &f{points}&c❤");
        assertThat(messages.getString("points-left")).isEqualTo("&eSua vida: &c{points}❤");
        assertThat(messages.getString("points-lost")).isEqualTo("&eSua vida: &c{points}❤ &7(-{lost})");
        assertThat(messages.getString("died-title-block_fight")).isEqualTo("&c{seconds}");
        assertThat(messages.getString("respawn-subtitle-block_fight")).isEmpty();
        assertThat(messages.getString("respawned-block_fight")).isEmpty();
        assertThat(messages.getString("final-kill-block_fight")).isEqualTo("{victim} &efoi jogado no void por {killer}&e. &b&lKILL FINAL!");
        assertThat(english.getString("points-lost")).isEqualTo("&eYour health: &c{points}❤ &7(-{lost})");
    }

    @Test
    void blockSumoHasTheRecordedBoardOfLivesItemsAndMessages() {
        MatchSettings portuguese = MatchSettings.from(texts.in(Language.PORTUGUESE));
        ConfigurationSection messages = texts.in(Language.PORTUGUESE).getConfigurationSection("messages");
        DuelSounds sounds = DuelSettings.from(texts.standard()).sounds();

        assertThat(portuguese.board().variants().get("block_sumo").title()).isEqualTo("&b&lBLOCK SUMÔ");
        assertThat(portuguese.board().variants().get("block_sumo").playing()).containsExactly("&8{code}", "", "Tempo restante: &a{time-left}",
            "Item bônus: &a{bonus-item}", "", "{lives-left}", "", "&amuxe.com.br");
        assertThat(Objectives.from(texts.in(Language.PORTUGUESE).getConfigurationSection("scoreboard.objectives")).livesLeft()).isEqualTo("{player}: &f{lives}&c❤");
        assertThat(messages.getString("kill-block_sumo")).isEqualTo("{victim} &efoi jogado no void por {killer}&e.");
        assertThat(messages.getString("gold-held")).isEqualTo("&6&lOURO: &f{seconds}s");
        assertThat(messages.getString("bonus-item")).isEqualTo("&eVocê recebeu: {item}&e!");
        assertThat(messages.getString("cannot-drop")).isEqualTo("&cVocê não pode dropar este item.");
        assertThat(messages.getStringList("special-item-spawned")).containsExactly("", "&6&lITEM ESPECIAL", "{item} &eapareceu no centro!", "");
        assertThat(sounds.bonusItem()).contains(new SoundCue(Sound.CHICKEN_EGG_POP, 1f, 2f));
        assertThat(sounds.specialItem()).contains(new SoundCue(Sound.FIREWORK_LAUNCH, 1f, 1f));
        assertThat(sounds.goldHeld()).contains(new SoundCue(Sound.FIRE, 0.05f, 1f));
        assertThat(sounds.jackhammer()).contains(new SoundCue(Sound.ZOMBIE_WOODBREAK, 1f, 1f));
    }

    @Test
    void blockSumoWaitsLongerWhileItsEightPlayersAreNotAllIn() {
        MatchSettings settings = MatchSettings.from(texts.in(Language.PORTUGUESE));

        assertThat(settings.startLength(new GameMode("block_sumo", "Block Sumô", 2, 8, 1))).isEqualTo(new StartLength(30, 5));
        assertThat(settings.startLength(new GameMode("sumo", "Sumô", 2, 2, 1))).isEqualTo(new StartLength(5, 5));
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
    void sumoAndTheBridgeHaveTheRecordedBoardsAndEveryDuelEndsWithTheWinnerInTheChat() {
        MatchSettings portuguese = MatchSettings.from(texts.in(Language.PORTUGUESE));
        MatchSettings english = MatchSettings.from(texts.in(Language.ENGLISH));

        assertThat(portuguese.board().variants()).containsOnlyKeys("sumo", "the_bridge", "pearl_fight", "block_fight", "block_sumo");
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
