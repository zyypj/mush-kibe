package br.com.muxe.core.bukkit.title;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record TitleDefinition(String id, int slot, ItemBuilder item, TitleAccess access, Optional<String> text, String preview, List<List<String>> frames,
                              int frameTicks, double height, double spacing) {

    public TitleDefinition {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(access, "access");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(preview, "preview");
        frames = frames.stream().map(List::copyOf).toList();
        if (text.isEmpty() && frames.isEmpty()) {
            throw new IllegalArgumentException("The title " + id + " needs a text or frames");
        }
        frameTicks = Math.max(1, frameTicks);
    }

    public boolean animated() {
        return !frames.isEmpty();
    }

    public String name() {
        return item.name() == null ? id : item.name();
    }
}
