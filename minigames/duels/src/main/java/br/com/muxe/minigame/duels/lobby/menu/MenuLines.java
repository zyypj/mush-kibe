package br.com.muxe.minigame.duels.lobby.menu;

import br.com.muxe.core.bukkit.credit.CreditFormat;
import br.com.muxe.minigame.api.lobby.top.TopEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

public final class MenuLines {

    public static final String TOP = "{top}";
    public static final int MAX_AMOUNT = 64;

    private MenuLines() {
    }

    public static List<String> top(LobbyMenuSettings.TopLines settings, List<TopEntry> entries, Function<UUID, String> colors) {
        List<String> lines = new ArrayList<>(settings.lines().size());
        for (int index = 0; index < settings.lines().size(); index++) {
            String format = settings.lines().get(index);
            if (index < entries.size()) {
                TopEntry entry = entries.get(index);
                lines.add(format.replace("{name}", colors.apply(entry.playerId()) + entry.name()).replace("{value}", CreditFormat.format(entry.value())));
            } else {
                lines.add(format.replace("{name}", settings.nobody()).replace("{value}", "0"));
            }
        }
        return lines;
    }

    public static List<String> expand(List<String> lore, List<String> top, int players) {
        List<String> expanded = new ArrayList<>();
        for (String line : lore) {
            if (line.trim().equals(TOP)) {
                expanded.addAll(top);
            } else {
                expanded.add(line.replace("{players}", CreditFormat.format(players)));
            }
        }
        return expanded;
    }

    public static String variant(String modeName, String familyName) {
        String prefix = familyName + " ";
        return modeName.startsWith(prefix) && modeName.length() > prefix.length() ? modeName.substring(prefix.length()) : modeName;
    }

    public static int amount(int players) {
        return Math.max(1, Math.min(MAX_AMOUNT, players));
    }
}
