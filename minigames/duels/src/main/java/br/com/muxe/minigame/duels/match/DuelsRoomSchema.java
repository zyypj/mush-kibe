package br.com.muxe.minigame.duels.match;

import br.com.muxe.core.bukkit.customroom.schema.SchemaReader;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import java.util.Objects;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public final class DuelsRoomSchema {

    public static final String SECTION = "custom-room";

    private DuelsRoomSchema() {
    }

    public static String build(LocalizedConfig texts) {
        YamlConfiguration schema = new YamlConfiguration();
        ConfigurationSection standard = Objects.requireNonNull(texts.standard().getConfigurationSection(SECTION), "Missing configuration section " + SECTION);
        for (String key : standard.getKeys(true)) {
            if (!standard.isConfigurationSection(key)) {
                schema.set(key, standard.get(key));
            }
        }
        for (Language language : Language.values()) {
            ConfigurationSection translated = texts.in(language).getConfigurationSection(SECTION);
            if (language == Language.DEFAULT || translated == null) {
                continue;
            }
            for (String key : translated.getKeys(true)) {
                if (translated.isString(key)) {
                    schema.set(SchemaReader.TRANSLATIONS + "." + language.tag() + "." + key, translated.getString(key));
                }
            }
        }
        return schema.saveToString();
    }
}
