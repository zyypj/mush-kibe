package br.com.muxe.minigame.api.runtime;

import br.com.muxe.minigame.api.match.Participant;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;

public final class RecordingState implements MatchState {

    public final List<String> calls = new ArrayList<>();
    public final List<Death> deaths = new ArrayList<>();
    public Optional<TeamColor> winner = Optional.empty();
    public int respawnSeconds = -1;
    public int protectionSeconds = -1;
    public boolean announcesEliminations = true;
    public boolean showsHealthBelowName = true;
    public OptionalInt healthPoints = OptionalInt.empty();
    public Optional<String> countdownVariant = Optional.empty();

    @Override
    public Optional<String> countdownVariant() {
        return countdownVariant;
    }

    @Override
    public void arrived(UUID player) {
        calls.add("arrived");
    }

    @Override
    public void starting() {
        calls.add("starting");
    }

    @Override
    public void spawned(Participant player) {
        calls.add("spawned " + player.name());
    }

    @Override
    public void started() {
        calls.add("started");
    }

    @Override
    public void died(Death death) {
        deaths.add(death);
    }

    @Override
    public int respawnSeconds(Participant player, int standard) {
        return respawnSeconds < 0 ? standard : respawnSeconds;
    }

    @Override
    public int respawnProtectionSeconds(int standard) {
        return protectionSeconds < 0 ? standard : protectionSeconds;
    }

    @Override
    public boolean announcesEliminations() {
        return announcesEliminations;
    }

    @Override
    public boolean showsHealthBelowName() {
        return showsHealthBelowName;
    }

    @Override
    public OptionalInt healthPoints(Participant player) {
        return healthPoints;
    }

    @Override
    public void ending(Optional<TeamColor> winner) {
        calls.add("ending");
    }

    @Override
    public void ended(Optional<TeamColor> winner) {
        calls.add("ended");
        this.winner = winner;
    }

    @Override
    public void optionsChanged() {
        calls.add("options changed");
    }

    @Override
    public void closed() {
        calls.add("closed");
    }

    @Override
    public Map<String, String> placeholders(Optional<Participant> viewer) {
        return Map.of("points", "7");
    }
}
