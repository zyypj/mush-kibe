package br.com.muxe.minigame.duels.match;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.customroom.schema.SchemaReader;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.combat.knockback.KnockbackProfile;
import br.com.muxe.core.common.combat.knockback.KnockbackSetting;
import br.com.muxe.core.common.customroom.domain.RoomOptions;
import br.com.muxe.core.common.customroom.schema.ModeContext;
import br.com.muxe.core.common.customroom.schema.OptionEntry;
import br.com.muxe.core.common.customroom.schema.OptionEntry.Decimal;
import br.com.muxe.core.common.customroom.schema.OptionEntry.Link;
import br.com.muxe.core.common.customroom.schema.OptionEntry.Stepper;
import br.com.muxe.core.common.customroom.schema.OptionPage;
import br.com.muxe.core.common.customroom.schema.RoomEditor;
import br.com.muxe.core.common.customroom.schema.RoomSchema;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.duels.DuelsPlugin;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DuelsRoomSchemaTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");
    private static final KnockbackProfile CLASSIC = KnockbackProfile.VANILLA;
    private static final KnockbackProfile SUMO = KnockbackSetting.VERTICAL.write(KnockbackSetting.HORIZONTAL.write(KnockbackProfile.VANILLA, "0.75"), "0.355");

    @Test
    void theOptionsPageHasTheTeamSizeAndTheKnockbackInEveryLanguage() {
        String schema = DuelsRoomSchema.build(TEXTS, CLASSIC, Map.of("sumo", SUMO));

        RoomSchema portuguese = SchemaReader.parse("duels", schema, Language.PORTUGUESE);
        RoomSchema english = SchemaReader.parse("duels", schema, Language.ENGLISH);

        assertThat(portuguese.root()).isEqualTo("options");
        OptionPage options = portuguese.page("options").orElseThrow();
        assertThat(options.title()).isEqualTo("Opções");
        assertThat(options.rows()).isEqualTo(3);
        assertThat(options.backSlot()).isEqualTo(21);
        assertThat(options.entries()).extracting(OptionEntry::slot).containsExactly(10, 11);
        assertThat(options.entries().get(0)).isInstanceOf(Stepper.class);
        assertThat(options.entries().get(1)).isInstanceOfSatisfying(Link.class, link -> assertThat(link.page()).isEqualTo("knockback"));
        assertThat(portuguese.page("knockback")).map(OptionPage::title).contains("Alterar knockback");
        assertThat(english.page("options")).map(OptionPage::title).contains("Options");
        assertThat(english.page("knockback")).map(OptionPage::title).contains("Change knockback");
    }

    @Test
    void theKnockbackPageStartsFromTheProfileOfTheChosenMode() {
        RoomSchema schema = SchemaReader.parse("duels", DuelsRoomSchema.build(TEXTS, CLASSIC, Map.of("sumo", SUMO)));
        Decimal vertical = schema.entries(Decimal.class).stream().filter(entry -> entry.key().equals("knockback.vertical")).findFirst().orElseThrow();

        RoomEditor sumo = new RoomEditor(schema, new ModeContext("sumo", 1, 2, 2));
        RoomEditor classic = new RoomEditor(schema, new ModeContext("classic", 1, 2, 2));

        assertThat(sumo.decimal(vertical, RoomOptions.EMPTY)).isEqualTo("0.355");
        assertThat(classic.decimal(vertical, RoomOptions.EMPTY)).isEqualTo(KnockbackSetting.VERTICAL.read(CLASSIC));
    }
}
