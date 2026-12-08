package br.com.muxe.minigame.duels.mode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.bukkit.configuration.ConfigurationSection;

public final class DuelModes {

    private final Map<String, DuelMode> modes;
    private final Map<String, FamilyRules> families;

    public DuelModes(Map<String, DuelMode> modes, Map<String, FamilyRules> families) {
        this.modes = Collections.unmodifiableMap(new LinkedHashMap<>(modes));
        this.families = Collections.unmodifiableMap(new LinkedHashMap<>(families));
        for (DuelMode mode : modes.values()) {
            if (!families.containsKey(mode.family())) {
                throw new IllegalArgumentException("Mode " + mode.id() + " uses the unknown family " + mode.family());
            }
        }
    }

    public static DuelModes from(ConfigurationSection root) {
        Map<String, FamilyRules> families = new LinkedHashMap<>();
        ConfigurationSection familySection = root.getConfigurationSection("families");
        if (familySection != null) {
            for (String id : familySection.getKeys(false)) {
                families.put(id, FamilyRules.from(id, familySection.getConfigurationSection(id)));
            }
        }
        Map<String, DuelMode> modes = new LinkedHashMap<>();
        ConfigurationSection modeSection = root.getConfigurationSection("modes");
        if (modeSection != null) {
            for (String id : modeSection.getKeys(false)) {
                ConfigurationSection mode = modeSection.getConfigurationSection(id);
                String family = mode.getString("family", id);
                modes.put(id, new DuelMode(id, family, mode.getString("kit", family)));
            }
        }
        return new DuelModes(modes, families);
    }

    public Optional<DuelMode> mode(String id) {
        return Optional.ofNullable(modes.get(id));
    }

    public DuelMode require(String id) {
        return mode(id).orElseThrow(() -> new IllegalArgumentException("Unknown duel mode " + id));
    }

    public FamilyRules rules(String modeId) {
        return families.get(require(modeId).family());
    }

    public Optional<FamilyRules> family(String id) {
        return Optional.ofNullable(families.get(id));
    }

    public List<FamilyRules> families() {
        return List.copyOf(families.values());
    }

    public List<DuelMode> modes() {
        return List.copyOf(modes.values());
    }

    public List<DuelMode> modesOf(String family) {
        List<DuelMode> found = new ArrayList<>();
        for (DuelMode mode : modes.values()) {
            if (mode.family().equals(family)) {
                found.add(mode);
            }
        }
        return found;
    }

    public Set<String> modesWith(DuelStyle style) {
        return modes.values().stream().filter(mode -> families.get(mode.family()).style() == style).map(DuelMode::id)
            .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public record DuelMode(String id, String family, String kit) {
    }
}
