package br.com.muxe.minigame.duels.kit;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

public record KitLayout(Map<Integer, Integer> sources) {

    public static final KitLayout DEFAULT = new KitLayout(Map.of());

    public KitLayout {
        sources = Map.copyOf(sources);
    }

    public static KitLayout parse(String text) {
        if (text == null || text.isBlank()) {
            return DEFAULT;
        }
        Map<Integer, Integer> sources = new LinkedHashMap<>();
        for (String pair : text.split(",")) {
            String[] parts = pair.split(":");
            if (parts.length != 2) {
                return DEFAULT;
            }
            try {
                sources.put(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()));
            } catch (NumberFormatException exception) {
                return DEFAULT;
            }
        }
        return new KitLayout(sources);
    }

    public String text() {
        StringBuilder text = new StringBuilder();
        new TreeMap<>(sources).forEach((slot, source) -> {
            if (!text.isEmpty()) {
                text.append(',');
            }
            text.append(slot).append(':').append(source);
        });
        return text.toString();
    }

    public boolean isDefault() {
        return sources.isEmpty();
    }

    public boolean fits(Set<Integer> kitSlots) {
        if (sources.isEmpty()) {
            return true;
        }
        Set<Integer> used = new HashSet<>(sources.values());
        return used.size() == sources.size() && used.equals(kitSlots) && sources.keySet().stream().allMatch(Kit::editable);
    }

    public Optional<Integer> sourceOf(int slot) {
        return Optional.ofNullable(sources.get(slot));
    }
}
