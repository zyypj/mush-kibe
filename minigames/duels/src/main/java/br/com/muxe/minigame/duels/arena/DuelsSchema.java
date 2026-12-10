package br.com.muxe.minigame.duels.arena;

import br.com.muxe.minigame.api.arena.ArenaSchema;
import br.com.muxe.minigame.duels.mode.DuelModes;
import br.com.muxe.minigame.duels.mode.DuelStyle;
import br.com.muxe.minigame.engine.mode.GameMode;
import br.com.muxe.minigame.engine.setup.LinkedBlock;
import br.com.muxe.minigame.engine.setup.SetupStep;
import br.com.muxe.minigame.engine.setup.StepKind;
import java.util.List;
import java.util.Set;
import org.bukkit.configuration.ConfigurationSection;

public final class DuelsSchema {

    public static final SetupStep WAITING_SPAWN = ArenaSchema.WAITING_SPAWN;
    public static final SetupStep WAITING_AREA = ArenaSchema.WAITING_AREA;
    public static final SetupStep SPECTATOR = ArenaSchema.SPECTATOR;
    public static final SetupStep VOID = ArenaSchema.VOID;
    public static final SetupStep SPAWN = ArenaSchema.SPAWN;
    public static final SetupStep BUILD_LIMIT = SetupStep.optional("limite", "Altura máxima de construção", StepKind.HEIGHT, false);
    public static final SetupStep GOAL = new SetupStep("gol", "Gol", StepKind.REGION, true, 2, 2, List.of("&e&lGOL", "{team}", "&7Pos {index}"));
    public static final SetupStep CAGE = new SetupStep("jaula", "Jaula", StepKind.REGION, true, 0, 2, List.of("&b&lJAULA", "{team}", "&7Pos {index}"));
    public static final SetupStep BED = SetupStep.single("cama", "Cama", StepKind.BLOCK, true, "&c&lCAMA", "{team}");

    private static final String BED_MATERIAL = "BED_BLOCK";
    private static final int BED_SEARCH_RADIUS = 20;

    private DuelsSchema() {
    }

    public static ArenaSchema from(List<GameMode> modes, ConfigurationSection modesSection, DuelModes duels) {
        Set<String> bridges = duels.modesWith(DuelStyle.BRIDGE);
        Set<String> beds = duels.modesWith(DuelStyle.BEDS);
        return ArenaSchema.builder(modes)
            .waiting()
            .spectator()
            .voidHeight()
            .step(BUILD_LIMIT)
            .teamSpawn()
            .stepsFor(bridges, GOAL)
            .stepsFor(bridges, CAGE)
            .stepsFor(beds, BED)
            .linked(new LinkedBlock(BED, Set.of(BED_MATERIAL), BED_SEARCH_RADIUS))
            .fixedTeams(modesSection)
            .build();
    }
}
