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

    public static <T> Optional<KitLayout> of(Map<Integer, T> kitItems, Map<Integer, T> placed) {
        if (kitItems.size() != placed.size()) {
            return Optional.empty();
        }
        Map<Integer, Integer> sources = new LinkedHashMap<>();
        Set<Integer> used = new HashSet<>();
        for (Map.Entry<Integer, T> entry : new TreeMap<>(placed).entrySet()) {
            if (!Kit.editable(entry.getKey())) {
                return Optional.empty();
            }
            Integer source = kitItems.containsKey(entry.getKey()) && !used.contains(entry.getKey()) && kitItems.get(entry.getKey()).equals(entry.getValue())
                ? entry.getKey() : null;
            if (source == null) {
                source = new TreeMap<>(kitItems).entrySet().stream()
                    .filter(candidate -> !used.contains(candidate.getKey()) && candidate.getValue().equals(entry.getValue()))
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse(null);
            }
            if (source == null) {
                return Optional.empty();
            }
            used.add(source);
            sources.put(entry.getKey(), source);
        }
        boolean unchanged = sources.entrySet().stream().allMatch(entry -> entry.getKey().equals(entry.getValue()));
        return Optional.of(unchanged ? DEFAULT : new KitLayout(sources));
    }

    public Map<Integer, Integer> editorSources(Set<Integer> kitSlots) {
        if (isDefault() || !fits(kitSlots)) {
            Map<Integer, Integer> identity = new TreeMap<>();
            kitSlots.forEach(slot -> identity.put(slot, slot));
            return identity;
        }
        return new TreeMap<>(sources);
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
