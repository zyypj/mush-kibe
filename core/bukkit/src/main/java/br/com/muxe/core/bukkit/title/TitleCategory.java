package br.com.muxe.core.bukkit.title;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import java.util.List;
import java.util.Objects;

public record TitleCategory(String id, int slot, ItemBuilder item, List<TitleDefinition> titles) {

    public TitleCategory {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(item, "item");
        titles = List.copyOf(titles);
    }

    public String name() {
        return item.name() == null ? id : item.name();
    }
}
