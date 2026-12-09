package br.com.muxe.minigame.api.cosmetic;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.SignedSkin;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.BiFunction;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

class SceneCosmeticsTest {

    private final Vec origin = new Vec(4.5, 70, -1.5);

    @Test
    void theDyeOfATeamIsTheWoolColourOfThatTeam() {
        assertThat(SceneCosmetics.dye(TeamColor.VERMELHO)).hasValue(14);
        assertThat(SceneCosmetics.dye(TeamColor.AZUL)).hasValue(11);
        assertThat(SceneCosmetics.dye(TeamColor.BRANCO)).hasValue(0);
    }

    @Test
    void aFinalKillSceneCarriesTheVictimsSkinAndTeamDye() {
        SignedSkin skin = new SignedSkin("value", "signature");

        Scene scene = SceneCosmetics.victimScene(origin, new Vec(0, 0, 1), Optional.of(skin), SceneCosmetics.dye(TeamColor.VERDE));

        assertThat(scene.dye()).hasValue(5);
        assertThat(scene.body()).contains(skin);
        assertThat(scene.skin()).contains("value");
        assertThat(scene.riders()).isEmpty();
        assertThat(scene.area().size()).isEqualTo(Scene.REACH * 2 * Scene.REACH * 2);
    }

    @Test
    void aFinalKillSceneWithoutATeamHasNoDye() {
        assertThat(SceneCosmetics.victimScene(origin, new Vec(0, 0, 1), Optional.empty(), OptionalInt.empty()).dye()).isEmpty();
    }

    @Test
    void aReplayedVictoryIsStagedWhereTheWinnerStandsNow() {
        World arena = world();
        Location now = new Location(arena, 10, 64, 3, 90, 0);

        assertThat(SceneCosmetics.standing(player(true, now), arena)).contains(now);
    }

    @Test
    void aWinnerWhoLeftTheArenaKeepsTheFirstStaging() {
        World arena = world();

        assertThat(SceneCosmetics.standing(player(false, new Location(arena, 0, 64, 0)), arena)).isEmpty();
        assertThat(SceneCosmetics.standing(player(true, new Location(world(), 0, 64, 0)), arena)).isEmpty();
    }

    private static World world() {
        return proxy(World.class, (method, args) -> null);
    }

    private static Player player(boolean online, Location at) {
        return proxy(Player.class, (method, args) -> switch (method) {
            case "isOnline" -> online;
            case "getWorld" -> at.getWorld();
            case "getLocation" -> at.clone();
            default -> null;
        });
    }

    private static <T> T proxy(Class<T> type, BiFunction<String, Object[], Object> answers) {
        Object[] self = new Object[1];
        self[0] = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (instance, method, args) -> switch (method.getName()) {
            case "equals" -> instance == args[0];
            case "hashCode" -> System.identityHashCode(instance);
            case "toString" -> type.getSimpleName();
            default -> answers.apply(method.getName(), args);
        });
        return type.cast(self[0]);
    }
}
