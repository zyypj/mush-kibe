package br.com.muxe.minigame.duels.mission;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.bukkit.mission.config.MissionConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.core.common.mission.domain.Mission;
import br.com.muxe.core.common.mission.domain.MissionGoal;
import br.com.muxe.minigame.duels.DuelsPlugin;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MissionTemplatesTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");
    private static final MissionConfig PORTUGUESE = MissionConfig.from(MissionTemplates.expand(TEXTS.standard()), DuelsGoal::find);
    private static final MissionConfig ENGLISH = MissionConfig.from(MissionTemplates.expand(TEXTS.in(Language.ENGLISH)), DuelsGoal::find);

    @Test
    void theBridgeMissionsFollowTheReference() {
        Mission bingo = mission(PORTUGUESE.catalog().daily(), "the_bridge-bingo");

        assertThat(bingo.goal()).isEqualTo(new MissionGoal("THE_BRIDGE:GOALS", false));
        assertThat(bingo.target()).isEqualTo(25);
        assertThat(bingo.xp()).isEqualTo(200);
        assertThat(PORTUGUESE.texts("the_bridge-bingo").name()).isEqualTo("Bingo!");
        assertThat(PORTUGUESE.texts("the_bridge-bingo").description()).containsExactly("&fFaça 25 pontos no", "&fThe Bridge: {progress}");
        assertThat(PORTUGUESE.texts("the_bridge-bingo").mode()).isEqualTo("The Bridge");
        assertThat(PORTUGUESE.texts("the_bridge-sem-piedade").description()).containsExactly("&fCause 1.000 de dano no", "&fmodo The Bridge: {progress}");
        Mission blocks = mission(PORTUGUESE.catalog().weekly(), "the_bridge-mudando-o-mapa");
        assertThat(blocks.target()).isEqualTo(4000);
        assertThat(blocks.xp()).isEqualTo(800);
        assertThat(blocks.credits()).isEqualTo(15);
    }

    @Test
    void killTargetsDependOnWhetherTheModeRespawns() {
        assertThat(mission(PORTUGUESE.catalog().daily(), "the_bridge-assassino").target()).isEqualTo(30);
        assertThat(mission(PORTUGUESE.catalog().daily(), "gladiator-assassino").target()).isEqualTo(10);
        assertThat(PORTUGUESE.catalog().daily()).noneMatch(mission -> mission.id().equals("boxing-assassino"));
    }

    @Test
    void generalMissionsGiveXpForAnyModeAndTheCreditPathCountsTheWeek() {
        Mission streak = mission(PORTUGUESE.catalog().weekly(), "imparavel");

        assertThat(streak.goal()).isEqualTo(new MissionGoal("ANY:WIN_STREAK", true));
        assertThat(streak.xp()).isEqualTo(500);
        assertThat(PORTUGUESE.texts("imparavel").mode()).isEqualTo("Qualquer modo");
        assertThat(PORTUGUESE.texts("fanatico").description()).containsExactly("&fJogue por 25 minutos no", "&fDuels: {progress}");
        assertThat(PORTUGUESE.catalog().creditPath()).extracting(Mission::goal).containsExactly(MissionGoal.WEEKLY_MISSIONS);
        assertThat(PORTUGUESE.catalog().creditPath().getFirst().target()).isEqualTo(5);
    }

    @Test
    void everyModeAloneFillsTheDailyAndWeeklyDraws() {
        for (String family : TEXTS.standard().getStringList("lobby.family-order")) {
            String scope = family.toUpperCase() + ":";
            long daily = PORTUGUESE.catalog().daily().stream().filter(mission -> mission.goal().id().startsWith(scope)).count();
            long weekly = PORTUGUESE.catalog().weekly().stream()
                .filter(mission -> mission.goal().id().startsWith(scope) || mission.goal().id().startsWith(DuelsGoal.ANY + ":")).count();

            assertThat(daily).as(family).isGreaterThanOrEqualTo(PORTUGUESE.catalog().dailyCount());
            assertThat(weekly).as(family).isGreaterThanOrEqualTo(PORTUGUESE.catalog().weeklyCount());
        }
    }

    @Test
    void theMissionsAreTranslatedWithTheEnglishModeNames() {
        assertThat(ENGLISH.texts("block_sumo-vitorioso").name()).isEqualTo("Victorious");
        assertThat(ENGLISH.texts("block_sumo-vitorioso").description()).containsExactly("&fWin 5 games of", "&fBlock Sumo: {progress}");
        assertThat(ENGLISH.texts("imparavel").mode()).isEqualTo("Any mode");
        assertThat(ENGLISH.menu().title()).isEqualTo("Duels Missions");
        assertThat(ENGLISH.catalog()).isEqualTo(PORTUGUESE.catalog());
    }

    private static Mission mission(List<Mission> pool, String id) {
        Optional<Mission> found = pool.stream().filter(mission -> mission.id().equals(id)).findFirst();
        assertThat(found).as(id).isPresent();
        return found.get();
    }
}
