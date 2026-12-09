package br.com.muxe.minigame.duels.preferences.infrastructure.postgres;

import br.com.muxe.core.common.persistence.sql.Column;
import br.com.muxe.core.common.persistence.sql.Select;
import br.com.muxe.core.common.persistence.sql.Sql;
import br.com.muxe.core.common.persistence.sql.Table;
import br.com.muxe.core.common.persistence.sql.Write;
import br.com.muxe.core.common.persistence.sql.type.SqlType;
import br.com.muxe.minigame.duels.kit.KitLayout;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferencesRepository;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class PostgresDuelPreferencesRepository implements DuelPreferencesRepository {

    private static final Table SETTINGS = Table.of("duels", "player_settings");
    private static final Column<UUID> PLAYER_ID = SETTINGS.column("player_id", SqlType.UUID);
    private static final Column<String> CHAT_FAMILY = SETTINGS.column("chat_family", SqlType.TEXT);
    private static final Column<Boolean> SPECTATORS = SETTINGS.column("spectators", SqlType.BOOLEAN);
    private static final Column<Boolean> QUICK_PLAY = SETTINGS.column("quick_play", SqlType.BOOLEAN);
    private static final Column<Integer> PING_RANGE = SETTINGS.column("ping_range", SqlType.INTEGER);
    private static final Column<Boolean> PROJECTILE_TRAILS = SETTINGS.column("projectile_trails", SqlType.BOOLEAN);
    private static final Column<String> MISSION_MODES = SETTINGS.column("mission_modes", SqlType.TEXT);
    private static final Column<Instant> UPDATED_AT = SETTINGS.column("updated_at", SqlType.TIMESTAMPTZ);

    private static final Table LAYOUTS = Table.of("duels", "kit_layouts");
    private static final Column<UUID> LAYOUT_PLAYER = LAYOUTS.column("player_id", SqlType.UUID);
    private static final Column<String> KIT = LAYOUTS.column("kit", SqlType.TEXT);
    private static final Column<String> LAYOUT = LAYOUTS.column("layout", SqlType.TEXT);
    private static final Column<Instant> LAYOUT_UPDATED_AT = LAYOUTS.column("updated_at", SqlType.TIMESTAMPTZ);

    private static final Select<DuelPreferences> FIND = Sql.select(CHAT_FAMILY, SPECTATORS, QUICK_PLAY, PING_RANGE, PROJECTILE_TRAILS, MISSION_MODES).from(SETTINGS)
        .where(PLAYER_ID.eq())
        .map(row -> new DuelPreferences(row.get(CHAT_FAMILY), row.get(SPECTATORS), row.get(QUICK_PLAY), row.get(PING_RANGE),
            row.get(PROJECTILE_TRAILS), DuelPreferences.parseModes(row.get(MISSION_MODES))))
        .named("duels.preferences.find");

    private static final Write<Void> SAVE = Sql.<Void>insertInto(SETTINGS)
        .value(PLAYER_ID)
        .value(CHAT_FAMILY)
        .value(SPECTATORS)
        .value(QUICK_PLAY)
        .value(PING_RANGE)
        .value(PROJECTILE_TRAILS)
        .value(MISSION_MODES)
        .value(UPDATED_AT)
        .onConflict(PLAYER_ID).doUpdate(CHAT_FAMILY, SPECTATORS, QUICK_PLAY, PING_RANGE, PROJECTILE_TRAILS, MISSION_MODES, UPDATED_AT)
        .named("duels.preferences.save");

    private static final Select<StoredLayout> FIND_LAYOUTS = Sql.select(KIT, LAYOUT).from(LAYOUTS)
        .where(LAYOUT_PLAYER.eq())
        .map(row -> new StoredLayout(row.get(KIT), row.get(LAYOUT)))
        .named("duels.kit_layouts.find");

    private static final Write<Void> SAVE_LAYOUT = Sql.<Void>insertInto(LAYOUTS)
        .value(LAYOUT_PLAYER)
        .value(KIT)
        .value(LAYOUT)
        .value(LAYOUT_UPDATED_AT)
        .onConflict(LAYOUT_PLAYER, KIT).doUpdate(LAYOUT, LAYOUT_UPDATED_AT)
        .named("duels.kit_layouts.save");

    private static final Write<Void> REMOVE_LAYOUT = Sql.deleteFrom(LAYOUTS)
        .where(LAYOUT_PLAYER.eq().and(KIT.eq()))
        .named("duels.kit_layouts.remove");

    @Override
    public Optional<DuelPreferences> find(UUID playerId) {
        return FIND.first(PLAYER_ID.is(playerId));
    }

    @Override
    public void save(UUID playerId, DuelPreferences preferences, Instant at) {
        SAVE.execute(PLAYER_ID.is(playerId), CHAT_FAMILY.is(preferences.chatFamily()), SPECTATORS.is(preferences.spectators()),
            QUICK_PLAY.is(preferences.quickPlay()), PING_RANGE.is(preferences.pingRange()), PROJECTILE_TRAILS.is(preferences.projectileTrails()),
            MISSION_MODES.is(preferences.modesText()), UPDATED_AT.is(at));
    }

    @Override
    public Map<String, KitLayout> layouts(UUID playerId) {
        Map<String, KitLayout> layouts = new LinkedHashMap<>();
        for (StoredLayout stored : FIND_LAYOUTS.list(LAYOUT_PLAYER.is(playerId))) {
            layouts.put(stored.kit(), KitLayout.parse(stored.layout()));
        }
        return layouts;
    }

    @Override
    public void saveLayout(UUID playerId, String kit, KitLayout layout, Instant at) {
        SAVE_LAYOUT.execute(LAYOUT_PLAYER.is(playerId), KIT.is(kit), LAYOUT.is(layout.text()), LAYOUT_UPDATED_AT.is(at));
    }

    @Override
    public void removeLayout(UUID playerId, String kit) {
        REMOVE_LAYOUT.execute(LAYOUT_PLAYER.is(playerId), KIT.is(kit));
    }

    private record StoredLayout(String kit, String layout) {
    }
}
