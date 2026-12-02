package br.com.muxe.core.bukkit.title;

import java.util.List;
import java.util.Objects;

public record TitleFormats(String ping, List<PingColor> pingColors, String worstPing, String hour, String hours, String noClan, String noMedal, double height) {

    public TitleFormats {
        Objects.requireNonNull(ping, "ping");
        pingColors = List.copyOf(pingColors);
        Objects.requireNonNull(worstPing, "worstPing");
        Objects.requireNonNull(hour, "hour");
        Objects.requireNonNull(hours, "hours");
        Objects.requireNonNull(noClan, "noClan");
        Objects.requireNonNull(noMedal, "noMedal");
    }

    public String pingColor(int milliseconds) {
        return pingColors.stream().filter(color -> milliseconds < color.below()).findFirst().map(PingColor::color).orElse(worstPing);
    }

    public record PingColor(int below, String color) {
    }
}
