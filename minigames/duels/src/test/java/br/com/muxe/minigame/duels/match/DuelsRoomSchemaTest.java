package br.com.muxe.minigame.duels.match;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.customroom.schema.SchemaReader;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.customroom.schema.OptionPage;
import br.com.muxe.core.common.customroom.schema.RoomSchema;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.duels.DuelsPlugin;
import org.junit.jupiter.api.Test;

class DuelsRoomSchemaTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");

    @Test
    void thePrivateRoomSchemaHasOneOptionsPageInEveryLanguage() {
        String schema = DuelsRoomSchema.build(TEXTS);

        RoomSchema portuguese = SchemaReader.parse("duels", schema, Language.PORTUGUESE);
        RoomSchema english = SchemaReader.parse("duels", schema, Language.ENGLISH);

        assertThat(portuguese.root()).isEqualTo("options");
        assertThat(portuguese.page("options")).map(OptionPage::title).contains("Opções da sala");
        assertThat(english.page("options")).map(OptionPage::title).contains("Room options");
    }
}
