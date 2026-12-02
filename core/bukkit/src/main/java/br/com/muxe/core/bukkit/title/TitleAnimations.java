package br.com.muxe.core.bukkit.title;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.bukkit.configuration.file.YamlConfiguration;

public final class TitleAnimations {

    public static final String FOLDER = "titles/";

    private static final Pattern NAME = Pattern.compile("[a-z0-9-]{1,48}");

    private TitleAnimations() {
    }

    public static List<List<String>> bundled(String name) {
        if (!NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Invalid title animation name: " + name);
        }
        InputStream stream = TitleAnimations.class.getClassLoader().getResourceAsStream(FOLDER + name + ".yml");
        if (stream == null) {
            throw new IllegalArgumentException("No bundled title animation " + name);
        }
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return frames(YamlConfiguration.loadConfiguration(reader));
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read the title animation " + name, exception);
        }
    }

    static List<List<String>> frames(YamlConfiguration yaml) {
        List<List<String>> frames = new ArrayList<>();
        for (Object frame : yaml.getList("frames", List.of())) {
            if (frame instanceof List<?> lines) {
                frames.add(lines.stream().map(String::valueOf).toList());
            }
        }
        return List.copyOf(frames);
    }
}
