package br.com.muxe.minigame.duels.stats.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public record StatsSlot(StatsScope scope, String target, StatsPeriod period, LocalDate start) {

    public static final List<StatsPeriod> MODE_PERIODS = List.of(StatsPeriod.DAILY, StatsPeriod.TOTAL);

    public static List<StatsSlot> touchedBy(DuelOutcome outcome, Instant at, ZoneId zone) {
        List<StatsSlot> slots = new ArrayList<>();
        for (StatsPeriod period : StatsPeriod.values()) {
            slots.add(new StatsSlot(StatsScope.FAMILY, outcome.family(), period, period.start(at, zone)));
        }
        for (StatsPeriod period : MODE_PERIODS) {
            slots.add(new StatsSlot(StatsScope.MODE, outcome.mode(), period, period.start(at, zone)));
        }
        return List.copyOf(slots);
    }

    public static List<StatsSlot> xpFor(String family, Instant at, ZoneId zone) {
        List<StatsSlot> slots = new ArrayList<>();
        for (StatsPeriod period : StatsPeriod.values()) {
            slots.add(new StatsSlot(StatsScope.FAMILY, family, period, period.start(at, zone)));
        }
        return List.copyOf(slots);
    }
}
