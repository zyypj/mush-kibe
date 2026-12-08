package br.com.muxe.minigame.api.lobby.npc;

import br.com.muxe.core.bukkit.npc.NpcLabelLayout;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.api.lobby.Spot;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;

public record PersonalNpc(Spot spot, NpcLabelLayout labels, BiFunction<UUID, Language, List<String>> lines) {
}
