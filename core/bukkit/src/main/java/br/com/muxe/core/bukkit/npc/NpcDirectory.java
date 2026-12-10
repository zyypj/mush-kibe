package br.com.muxe.core.bukkit.npc;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class NpcDirectory {

    private final Map<String, Supplier<List<Listed>>> sources = new ConcurrentHashMap<>();

    public void provide(String source, Supplier<List<Listed>> npcs) {
        sources.put(source, npcs);
    }

    public void clear(String source) {
        sources.remove(source);
    }

    public List<Listed> all() {
        return sources.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .flatMap(source -> source.getValue().get().stream().sorted(Comparator.comparing(Listed::id)))
            .toList();
    }

    public record Listed(String source, String id, String action, String location) {
    }
}
