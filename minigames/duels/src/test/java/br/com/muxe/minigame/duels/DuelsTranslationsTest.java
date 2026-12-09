package br.com.muxe.minigame.duels;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

class DuelsTranslationsTest {

    private static final Set<String> COLOR_CODES_THAT_LOOK_READABLE = Set.of(
        "end-titles.victory.accent",
        "end-titles.victory.highlight",
        "end-titles.victory.base",
        "end-titles.defeat.accent",
        "end-titles.defeat.highlight",
        "end-titles.defeat.base",
        "lobby.blink-colors",
        "levels.rainbow.digits",
        "cosmetics.menus.final-kill.lore.stars-on",
        "cosmetics.menus.final-kill.lore.stars-off"
    );

    private final LocalizedConfig texts = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");

    @Test
    void everyReadableTextOfTheDuelsConfigHasAnEnglishVersion() {
        Set<String> missing = new LinkedHashSet<>(texts.untranslated(Language.ENGLISH, ""));
        missing.removeAll(COLOR_CODES_THAT_LOOK_READABLE);

        assertThat(missing).isEmpty();
    }

    @Test
    void theEnglishTextsKeepThePlaceholdersOfThePortugueseOnes() {
        ConfigurationSection portuguese = texts.in(Language.PORTUGUESE);
        ConfigurationSection english = texts.in(Language.ENGLISH);
        List<String> different = new ArrayList<>();
        for (String path : portuguese.getKeys(true)) {
            Object original = portuguese.get(path);
            Object translated = english.get(path);
            if (!placeholders(original).equals(placeholders(translated))) {
                different.add(path + ": " + placeholders(original) + " / " + placeholders(translated));
            }
        }

        assertThat(different).isEmpty();
    }

    private static Set<String> placeholders(Object value) {
        Set<String> found = new LinkedHashSet<>();
        if (value instanceof String text) {
            int start = text.indexOf('{');
            while (start >= 0) {
                int end = text.indexOf('}', start);
                if (end < 0) {
                    break;
                }
                found.add(text.substring(start, end + 1));
                start = text.indexOf('{', end);
            }
        } else if (value instanceof List<?> items) {
            items.forEach(item -> found.addAll(placeholders(item)));
        } else if (value instanceof Map<?, ?> map) {
            map.values().forEach(item -> found.addAll(placeholders(item)));
        }
        return found;
    }
}
