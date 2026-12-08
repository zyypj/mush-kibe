package br.com.muxe.minigame.duels.lobby;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.api.lobby.npc.LobbyNpc;
import br.com.muxe.minigame.duels.DuelsPlugin;
import br.com.muxe.minigame.duels.mode.DuelModes;
import br.com.muxe.minigame.duels.stats.application.query.FindDuelTopQuery;
import br.com.muxe.minigame.duels.stats.domain.StatsPeriod;
import br.com.muxe.minigame.duels.stats.domain.StatsScope;
import br.com.muxe.minigame.duels.stats.domain.TopCategory;
import java.util.List;
import org.junit.jupiter.api.Test;

class DuelsLobbyConfigTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");
    private static final List<LobbyNpc> NPCS = LobbyNpc.from(TEXTS.standard().getConfigurationSection("lobby.npcs"));
    private static final DuelModes MODES = DuelModes.from(TEXTS.standard());

    @Test
    void theLobbyHasTheCapturedNpcsWithTheirSkins() {
        assertThat(NPCS).hasSize(17);
        assertThat(NPCS).allMatch(npc -> npc.skin().isPresent());
        assertThat(NPCS).allMatch(npc -> npc.spot().world().equals("lobby"));
        LobbyNpc bridge = NPCS.stream().filter(npc -> npc.id().equals("the_bridge")).findFirst().orElseThrow();
        assertThat(bridge.action()).isEqualTo("the_bridge");
        assertThat(bridge.players()).containsExactly("the_bridge", "the_bridge_2v2", "the_bridge_3v3", "the_bridge_4v4", "the_bridge_1v1v1v1");
        assertThat(bridge.lines()).containsExactly("&b&lTHE BRIDGE", "&e{players} jogando");
        assertThat(bridge.spot().x()).isEqualTo(33.0);
    }

    @Test
    void theNewModesBlinkAndTheOtherServerModesDoNothingYet() {
        assertThat(npc("block_sumo").lines().getFirst()).isEqualTo("{blink}&lNOVO!");
        assertThat(npc("classic").lines().getFirst()).isEqualTo("{blink}&lNOVO!");
        assertThat(npc("sopa").action()).isEqualTo("nenhuma");
        assertThat(npc("hg_simulator").action()).isEqualTo("nenhuma");
        assertThat(npc("todos").players()).hasSize(MODES.modes().size());
        assertThat(npc("missoes").action()).isEqualTo("missoes");
    }

    @Test
    void theNpcsAreLabelledInEnglish() {
        List<LobbyNpc> english = LobbyNpc.from(TEXTS.in(Language.ENGLISH).getConfigurationSection("lobby.npcs"));

        assertThat(english).extracting(LobbyNpc::id).isEqualTo(NPCS.stream().map(LobbyNpc::id).toList());
        assertThat(english.stream().filter(npc -> npc.id().equals("todos")).findFirst().orElseThrow().lines()).containsExactly("&b&lALL MODES", "&e{players} playing");
    }

    @Test
    void modeTopsAreAskedWithTheModeScope() {
        assertThat(DuelsTops.query("WINSTREAK", DuelsTops.modeKey("the_bridge"), "DAILY", 3))
            .isEqualTo(new FindDuelTopQuery(TopCategory.WINSTREAK, StatsScope.MODE, "the_bridge", StatsPeriod.DAILY, 3));
        assertThat(DuelsTops.query("WINS", "the_bridge", "WEEKLY", 100))
            .isEqualTo(new FindDuelTopQuery(TopCategory.WINS, StatsScope.FAMILY, "the_bridge", StatsPeriod.WEEKLY, 100));
    }

    private static LobbyNpc npc(String id) {
        return NPCS.stream().filter(npc -> npc.id().equals(id)).findFirst().orElseThrow();
    }
}
