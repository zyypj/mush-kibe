package br.com.muxe.minigame.api.lobby.top;

public final class TopState {

    public static final int PAGES = 10;
    public static final int PAGE_SIZE = 10;
    public static final String GENERAL = "geral";

    private int page;
    private int period;
    private String mode = GENERAL;

    public int page() {
        return page;
    }

    public int period() {
        return period;
    }

    public String mode() {
        return mode;
    }

    public void nextPage() {
        nextPage(PAGES);
    }

    public void nextPage(int pages) {
        page = (page + 1) % Math.max(1, Math.min(PAGES, pages));
    }

    public void nextPeriod(int periods) {
        period = (period + 1) % Math.max(1, periods);
        page = 0;
    }

    public void mode(String value) {
        mode = value;
        page = 0;
    }
}
