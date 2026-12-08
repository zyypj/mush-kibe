package br.com.muxe.minigame.api.lobby.top;

import br.com.muxe.core.bukkit.credit.CreditFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.LongFunction;

public final class TopView {

    public static final int UPPER_LINES = 2 + TopState.PAGE_SIZE;
    public static final String LEVEL = "LEVEL";
    public static final String TOTAL = "TOTAL";

    private TopView() {
    }

    public static List<Double> gaps(TopTexts.Spacing spacing) {
        List<Double> gaps = new ArrayList<>();
        gaps.add(spacing.title());
        gaps.add(spacing.list());
        for (int entry = 1; entry < TopState.PAGE_SIZE; entry++) {
            gaps.add(spacing.entries());
        }
        gaps.add(spacing.click());
        gaps.add(spacing.periods());
        return List.copyOf(gaps);
    }

    public static double clickBoundary(TopTexts.Spacing spacing) {
        List<Double> gaps = gaps(spacing);
        double lastEntry = 0;
        for (int index = 0; index < UPPER_LINES - 1; index++) {
            lastEntry += gaps.get(index);
        }
        return lastEntry + spacing.click() / 2;
    }

    public static String period(TopBoardSettings board, TopState state) {
        return board.periods().get(state.period() % board.periods().size());
    }

    public static String value(TopBoardSettings board, TopTexts texts, TopState state, TopEntry entry, LongFunction<String> levelOfXp) {
        if (!LEVEL.equals(board.category())) {
            return CreditFormat.format(entry.value());
        }
        if (TOTAL.equals(period(board, state))) {
            return levelOfXp.apply(Math.max(0, entry.totalXp()));
        }
        return texts.xpValue().replace("{xp}", CreditFormat.format(entry.value()));
    }

    public static String emptyValue(TopBoardSettings board, TopTexts texts, TopState state) {
        if (LEVEL.equals(board.category()) && !TOTAL.equals(period(board, state))) {
            return texts.xpValue().replace("{xp}", "0");
        }
        return "0";
    }

    public static List<String> lines(TopBoardSettings board, TopTexts texts, TopState state, List<TopEntry> entries, Function<UUID, String> colors,
                                     LongFunction<String> levelOfXp, Function<String, String> modeTitle) {
        List<String> lines = new ArrayList<>();
        lines.add(board.header().orElse(texts.header()).replace("{page}", String.valueOf(state.page() + 1)).replace("{pages}", String.valueOf(board.pages())));
        String mode = TopState.GENERAL.equals(state.mode()) ? texts.general() : modeTitle.apply(state.mode());
        lines.add(board.title().replace("{mode}", mode));
        for (int index = 0; index < TopState.PAGE_SIZE; index++) {
            int position = state.page() * TopState.PAGE_SIZE + index + 1;
            if (position <= entries.size()) {
                TopEntry entry = entries.get(position - 1);
                String value = value(board, texts, state, entry, levelOfXp);
                lines.add(texts.entry().replace("{position}", String.valueOf(position)).replace("{name}", colors.apply(entry.playerId()) + entry.name()).replace("{value}", value));
            } else {
                lines.add(texts.empty().replace("{position}", String.valueOf(position)).replace("{value}", emptyValue(board, texts, state)));
            }
        }
        lines.add(texts.click());
        String selected = period(board, state);
        List<String> periods = new ArrayList<>();
        for (String period : board.periods()) {
            periods.add((period.equals(selected) ? texts.periodSelected() : texts.periodOther()).replace("{period}", texts.periodName(period)));
        }
        lines.add(String.join(" ", periods));
        return lines;
    }
}
