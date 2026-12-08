package br.com.muxe.minigame.api.lobby.npc;

import br.com.muxe.core.bukkit.credit.CreditFormat;
import java.util.List;

public final class NpcLines {

    private NpcLines() {
    }

    public static List<String> of(List<String> lines, int players, String blink) {
        return lines.stream().map(line -> line.replace("{players}", CreditFormat.format(players)).replace("{blink}", blink)).toList();
    }

    public static String blink(List<String> colors, long millis, long periodMillis) {
        if (colors.isEmpty()) {
            return "";
        }
        return colors.get((int) ((millis / periodMillis) % colors.size()));
    }
}
