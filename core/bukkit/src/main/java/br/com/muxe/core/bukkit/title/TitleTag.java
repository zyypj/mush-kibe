package br.com.muxe.core.bukkit.title;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TitleTag {

    private final TitlePackets packets;
    private final List<Integer> ids = new ArrayList<>();
    private final Map<UUID, Shown> shown = new HashMap<>();

    public TitleTag(TitlePackets packets) {
        this.packets = packets;
    }

    public void sync(Map<UUID, List<String>> wanted, Spot base, double spacing) {
        shown.entrySet().removeIf(entry -> {
            List<String> lines = wanted.get(entry.getKey());
            if (lines != null && lines.size() == entry.getValue().lines().size()) {
                return false;
            }
            packets.destroy(entry.getKey(), List.copyOf(ids.subList(0, entry.getValue().lines().size())));
            return true;
        });
        int most = wanted.values().stream().mapToInt(List::size).max().orElse(0);
        while (ids.size() < most) {
            ids.add(packets.create());
        }
        wanted.forEach((viewer, lines) -> {
            if (lines.isEmpty()) {
                return;
            }
            Shown before = shown.get(viewer);
            for (int line = 0; line < lines.size(); line++) {
                Spot spot = base.raised((lines.size() - 1 - line) * spacing);
                if (before == null) {
                    packets.spawn(viewer, ids.get(line), spot, lines.get(line));
                    continue;
                }
                if (!before.base().equals(base)) {
                    packets.move(viewer, ids.get(line), spot);
                }
                if (!before.lines().get(line).equals(lines.get(line))) {
                    packets.rename(viewer, ids.get(line), lines.get(line));
                }
            }
            shown.put(viewer, new Shown(List.copyOf(lines), base));
        });
    }

    public void clear() {
        shown.forEach((viewer, before) -> packets.destroy(viewer, List.copyOf(ids.subList(0, before.lines().size()))));
        shown.clear();
    }

    public boolean shownTo(UUID viewer) {
        return shown.containsKey(viewer);
    }

    public record Spot(double x, double y, double z) {

        public Spot raised(double height) {
            return new Spot(x, y + height, z);
        }
    }

    private record Shown(List<String> lines, Spot base) {
    }
}
