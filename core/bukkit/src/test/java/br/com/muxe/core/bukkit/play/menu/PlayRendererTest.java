package br.com.muxe.core.bukkit.play.menu;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.play.domain.PlayTopEntry;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class PlayRendererTest {

    private static final String CONFIG = """
        games:
          game:
            top-key: "modo:{mode}"
            top:
              lines:
                - "1 {name} {value}"
                - "2 {name} {value}"
              nobody: "..."
            modes:
              duo:
                name: "Duo 2v2"
                variant: "2v2"
              solo:
                name: "Solo 1v1"
                variant: "1v1"
            back:
              material: ARROW
              name: "Back"
            templates:
              mode:
                name: "{mode}"
                lore:
                  - "{players} playing"
                  - "{top}"
            menus:
              family:
                title: "Family"
                buttons:
                  solo:
                    slot: 1
                    action: play
                    mode: solo
                    template: mode
                    item:
                      material: STICK
                  duo:
                    slot: 2
                    action: play
                    mode: duo
                    template: mode
                    item:
                      material: STICK
                  solo-map:
                    slot: 3
                    action: maps
                    mode: solo
                    item:
                      material: PAPER
                      name: "Map ({variant})"
              mode:
                title: "Game {mode}"
                buttons:
                  play:
                    slot: 4
                    action: play
                    item:
                      material: STICK
                      name: "Play {mode}"
              all:
                title: "All"
                buttons:
                  family:
                    slot: 5
                    action: menu
                    menu: family
                    top: family
                    amount-players: true
                    item:
                      material: BED
                      name: "Family"
                      lore:
                        - "{players} playing"
                        - "{top}"
                  other:
                    slot: 6
                    action: game
                    group: other
                    amount-players: true
                    item:
                      material: BED
                      name: "Other {players}"
                  soon:
                    slot: 7
                    action: soon
                    item:
                      material: BED
            maps:
              map:
                material: EMPTY_MAP
              previous:
                slot: 45
                item:
                  material: ARROW
              next:
                slot: 53
                item:
                  material: ARROW
        """;

    private final PlayGame game = parse();
    private final UUID leader = UUID.randomUUID();
    private final Map<String, Integer> online = Map.of("solo", 3, "duo", 1200);
    private final PlayRenderer.Counts counts = new PlayRenderer.Counts() {
        @Override
        public int modes(Set<String> modes) {
            return modes.stream().mapToInt(mode -> online.getOrDefault(mode, 0)).sum();
        }

        @Override
        public int group(String group) {
            return 90;
        }
    };
    private final PlayRenderer.Tops tops = key -> key.equals("modo:solo") || key.equals("family") ? List.of(new PlayTopEntry(leader, "ana", 1500)) : List.of();

    @Test
    void aModeButtonShowsItsNamePlayersAndDailyTop() {
        List<PlayRenderer.Icon> icons = PlayRenderer.icons(game, game.menu("family").orElseThrow(), Optional.empty(), counts, tops, id -> "&b");

        assertThat(icons).extracting(PlayRenderer.Icon::slot).containsExactly(1, 2, 3);
        assertThat(icons.getFirst().item().name()).isEqualTo("Solo 1v1");
        assertThat(icons.getFirst().item().lore()).containsExactly("3 playing", "1 §bana 1.500", "2 ... 0");
        assertThat(icons.get(1).item().lore()).containsExactly("1.200 playing", "1 ... 0", "2 ... 0");
        assertThat(icons.get(2).item().name()).isEqualTo("Map (1v1)");
    }

    @Test
    void aMenuOpenedForAModeUsesThatModeInTheTitleAndButtons() {
        PlayMenu mode = game.menu("mode").orElseThrow();

        assertThat(PlayRenderer.title(game, mode, Optional.of("duo"))).isEqualTo("Game Duo 2v2");
        assertThat(PlayRenderer.icons(game, mode, Optional.of("duo"), counts, tops, id -> "").getFirst().item().name()).isEqualTo("Play Duo 2v2");
        assertThat(PlayRenderer.topKeys(game, mode, Optional.of("duo"))).isEmpty();
        assertThat(PlayRenderer.topKeys(game, game.menu("family").orElseThrow(), Optional.empty())).containsExactly("modo:solo", "modo:duo");
    }

    @Test
    void aMenuButtonCountsThePlayersOfEveryModeItOpensAndGameButtonsCountTheirServers() {
        List<PlayRenderer.Icon> icons = PlayRenderer.icons(game, game.menu("all").orElseThrow(), Optional.empty(), counts, tops, id -> "&b");

        assertThat(icons.getFirst().item().lore()).containsExactly("1.203 playing", "1 §bana 1.500", "2 ... 0");
        assertThat(icons.getFirst().item().amount()).isEqualTo(64);
        assertThat(icons.get(1).item().name()).isEqualTo("Other 90");
        assertThat(icons.get(1).item().amount()).isEqualTo(64);
        assertThat(icons.get(2).item().amount()).isEqualTo(1);
        assertThat(PlayRenderer.topKeys(game, game.menu("all").orElseThrow(), Optional.empty())).containsExactly("family");
    }

    @Test
    void theIconAmountFollowsThePlayersBetweenOneAndSixtyFour() {
        assertThat(PlayRenderer.amount(0)).isEqualTo(1);
        assertThat(PlayRenderer.amount(53)).isEqualTo(53);
        assertThat(PlayRenderer.amount(235)).isEqualTo(64);
    }

    private static PlayGame parse() {
        YamlConfiguration config = new YamlConfiguration();
        try {
            config.loadFromString(CONFIG);
        } catch (InvalidConfigurationException exception) {
            throw new IllegalStateException(exception);
        }
        return PlaySettings.from(config).game("game").orElseThrow();
    }
}
