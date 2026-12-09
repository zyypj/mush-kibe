package br.com.muxe.core.common.mission.domain;

import java.util.UUID;
import java.util.function.Predicate;

@FunctionalInterface
public interface MissionFilter {

    MissionFilter ALL = playerId -> mission -> true;

    Predicate<Mission> of(UUID playerId);
}
