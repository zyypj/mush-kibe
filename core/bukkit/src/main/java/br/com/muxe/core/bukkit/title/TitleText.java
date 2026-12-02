package br.com.muxe.core.bukkit.title;

import br.com.muxe.core.bukkit.text.Colors;
import java.util.List;
import java.util.Optional;

public final class TitleText {

    private TitleText() {
    }

    public static List<String> lines(TitleDefinition title, TitleValues values, TitleFormats formats, long tick) {
        if (title.animated()) {
            return title.frames().get((int) ((tick / title.frameTicks()) % title.frames().size()));
        }
        return render(title, values, formats, false).map(List::of).orElse(List.of());
    }

    public static List<String> shown(TitleDefinition title, TitleValues values, TitleFormats formats, long tick) {
        return lines(title, values, formats, tick).stream().map(Colors::translate).toList();
    }

    public static String preview(TitleDefinition title, TitleValues values, TitleFormats formats) {
        if (title.animated()) {
            return title.preview();
        }
        return render(title, values, formats, true).orElse(title.preview());
    }

    private static Optional<String> render(TitleDefinition title, TitleValues values, TitleFormats formats, boolean preview) {
        String text = title.text().orElseThrow();
        if (text.contains("{medal}") && values.medal().isEmpty() && !preview) {
            return Optional.empty();
        }
        int ping = values.ping().orElse(0);
        long hours = values.played().toHours();
        return Optional.of(text
            .replace("{ping}", formats.ping().replace("{color}", formats.pingColor(ping)).replace("{ping}", Integer.toString(ping)))
            .replace("{clan}", values.clan().orElse(formats.noClan()))
            .replace("{played}", (hours == 1 ? formats.hour() : formats.hours()).replace("{hours}", Long.toString(hours)))
            .replace("{year}", values.since().map(String::valueOf).orElse("?"))
            .replace("{medal}", values.medal().orElse(formats.noMedal())));
    }
}
