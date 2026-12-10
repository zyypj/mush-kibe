package br.com.muxe.minigame.duels.match;

import br.com.muxe.core.bukkit.customroom.schema.SchemaReader;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.combat.knockback.KnockbackProfile;
import br.com.muxe.core.common.combat.knockback.KnockbackSetting;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.api.customroom.KnockbackPage;
import java.util.Map;
import java.util.Objects;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public final class DuelsRoomSchema {

    public static final String SECTION = "custom-room";
    public static final String KNOCKBACK_TEXTS = "knockback";
    public static final int KNOCKBACK_BACK_SLOT = 30;

    private DuelsRoomSchema() {
    }

    public static String build(LocalizedConfig texts, KnockbackProfile standard, Map<String, KnockbackProfile> modes) {
        YamlConfiguration schema = tree(texts.standard(), standard, modes);
        for (Language language : Language.values()) {
            if (language == Language.DEFAULT) {
                continue;
            }
            YamlConfiguration translated = tree(texts.in(language), standard, modes);
            ConfigurationSection target = schema.createSection(SchemaReader.TRANSLATIONS + "." + language.tag());
            for (String key : translated.getKeys(true)) {
                Object value = translated.get(key);
                if (!(value instanceof ConfigurationSection) && !Objects.equals(value, schema.get(key))) {
                    target.set(key, value);
                }
            }
        }
        return schema.saveToString();
    }

    private static YamlConfiguration tree(ConfigurationSection root, KnockbackProfile standard, Map<String, KnockbackProfile> modes) {
        ConfigurationSection custom = Objects.requireNonNull(root.getConfigurationSection(SECTION), "Missing configuration section " + SECTION);
        YamlConfiguration schema = new YamlConfiguration();
        for (String key : custom.getKeys(true)) {
            if (!custom.isConfigurationSection(key) && !key.startsWith(KNOCKBACK_TEXTS + ".")) {
                schema.set(key, custom.get(key));
            }
        }
        ConfigurationSection pages = schema.isConfigurationSection("pages") ? schema.getConfigurationSection("pages") : schema.createSection("pages");
        ConfigurationSection knockbackTexts = custom.getConfigurationSection(KNOCKBACK_TEXTS);
        KnockbackPage.write(pages, standard, knockbackTexts == null ? new MemoryConfiguration() : knockbackTexts, KNOCKBACK_BACK_SLOT, "options");
        modes.forEach((mode, profile) -> {
            for (KnockbackSetting setting : KnockbackSetting.values()) {
                schema.set(SchemaReader.MODE_DEFAULTS + "." + mode + "." + KnockbackPage.ID + "." + setting.key(), setting.read(profile));
            }
        });
        return schema;
    }
}
