package br.com.muxe.minigame.api.spectator;

import br.com.muxe.core.bukkit.spectate.Spectatable;
import br.com.muxe.core.common.network.spectate.SpectateStatus;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.api.runtime.MatchService;
import br.com.muxe.minigame.api.runtime.MatchState;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;

public final class NetworkSpectators<S extends MatchState> implements Spectatable {

    private final MatchService<?, S> matches;
    private final Function<String, Optional<UUID>> online;
    private volatile Predicate<UUID> allows = player -> true;

    public NetworkSpectators(MatchService<?, S> matches, Function<String, Optional<UUID>> online) {
        this.matches = matches;
        this.online = online;
    }

    public void allowWhen(Predicate<UUID> rule) {
        this.allows = Objects.requireNonNull(rule, "rule");
    }

    @Override
    public SpectateStatus prepare(UUID viewer, String target, boolean bypass, boolean here) {
        Optional<UUID> player = online.apply(target);
        Optional<MatchRuntime<S>> runtime = player.flatMap(matches::of)
            .filter(found -> found.match().player(player.get()).isPresent() && !found.isWatching(player.get()));
        if (runtime.isEmpty()) {
            return SpectateStatus.NOT_PLAYING;
        }
        if (!bypass && !allows.test(player.get())) {
            return SpectateStatus.DISABLED;
        }
        if (here) {
            matches.leave(viewer);
            matches.watch(viewer, runtime.get());
        } else {
            matches.expectWatcher(viewer, runtime.get().match().code());
        }
        return SpectateStatus.ACCEPTED;
    }
}
