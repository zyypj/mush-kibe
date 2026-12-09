package br.com.muxe.core.bukkit.mission.menu;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.mission.announce.MissionTexts;
import br.com.muxe.core.bukkit.mission.config.MissionConfig;
import br.com.muxe.core.common.mission.domain.MissionBoard;
import br.com.muxe.core.common.mission.domain.MissionGoal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class MissionViewTest {

    private static final String CONFIG = """
        daily:
          the_bridge_bingo:
            goal: the_bridge_goals
            target: 25
            xp: 200
            mode: The Bridge
            name: Bingo
            description:
              - "&7Marque 25 pontos."
        menu:
          title: Missões
          rows: 5
          rows-with-back: 5
          xp-reward: "&b+{xp} XP ({mode})"
          mission:
            material: PAPER
            name: "&a{name}"
          categories:
            DAILY:
              slot: 10
              label: Diária
              item:
                material: INK_SACK
          back:
            slot: 40
            item:
              material: ARROW
        announce:
          xp: "&b+{xp} XP ({mode})"
        """;

    @Test
    void theXpRewardNamesTheModeOfTheMission() throws Exception {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.loadFromString(CONFIG);
        MissionConfig config = MissionConfig.from(yaml, goal -> Optional.of(new MissionGoal(goal, false)));
        MissionBoard board = MissionBoard.of(config.catalog().daily(), Map.of(), Map.of("the_bridge_bingo", LocalDate.of(2026, 12, 8)));
        MissionBoard.Entry entry = board.entries().getFirst();

        List<String> lore = MissionView.missionLore(config.menu(), config.texts("the_bridge_bingo"), entry, "Diária");

        assertThat(config.texts("the_bridge_bingo").mode()).isEqualTo("The Bridge");
        assertThat(lore).contains("&b+200 XP (The Bridge)");
        assertThat(MissionTexts.completion(config, entry).rewards()).containsExactly("&b+200 XP (The Bridge)");
    }
}
