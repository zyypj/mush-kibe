package br.com.muxe.minigame.api.cosmetic.trail;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;

public final class TrailViewers {

    private TrailViewers() {
    }

    public static <T> List<T> visible(List<T> viewers, Function<T, UUID> ids, UUID owner, Predicate<T> seesOthers) {
        return viewers.stream().filter(viewer -> owner.equals(ids.apply(viewer)) || seesOthers.test(viewer)).toList();
    }
}
