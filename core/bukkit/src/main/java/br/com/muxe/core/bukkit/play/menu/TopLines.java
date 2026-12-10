package br.com.muxe.core.bukkit.play.menu;

import br.com.muxe.core.bukkit.credit.CreditFormat;
import br.com.muxe.core.common.play.domain.PlayTopEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import org.bukkit.configuration.ConfigurationSection;

public record TopLines(List<String> lines, String nobody, Optional<String> empty) {

    public TopLines {
        lines = List.copyOf(lines);
    }

    static TopLines from(ConfigurationSection section) {
        if (section == null) {
            return new TopLines(List.of(), "...", Optional.empty());
        }
        return new TopLines(section.getStringList("lines"), section.getString("nobody", "..."), Optional.ofNullable(section.getString("empty")));
    }

    public int size() {
        return lines.size();
    }

    public List<String> render(List<PlayTopEntry> entries, Function<UUID, String> colors) {
        if (empty.isPresent() && entries.isEmpty()) {
            return List.of(empty.get());
        }
        int shown = empty.isPresent() ? Math.min(lines.size(), entries.size()) : lines.size();
        List<String> rendered = new ArrayList<>(shown);
        for (int index = 0; index < shown; index++) {
            String format = lines.get(index);
            if (index < entries.size()) {
                PlayTopEntry entry = entries.get(index);
                rendered.add(format.replace("{name}", colors.apply(entry.playerId()) + entry.name()).replace("{value}", CreditFormat.format(entry.value())));
            } else {
                rendered.add(format.replace("{name}", nobody).replace("{value}", "0"));
            }
        }
        return rendered;
    }
}
