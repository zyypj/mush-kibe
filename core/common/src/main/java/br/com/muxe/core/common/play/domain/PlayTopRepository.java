package br.com.muxe.core.common.play.domain;

import java.time.LocalDate;
import java.util.List;

public interface PlayTopRepository {

    List<PlayTopEntry> dailyWinstreak(String game, String key, LocalDate day, int limit);
}
