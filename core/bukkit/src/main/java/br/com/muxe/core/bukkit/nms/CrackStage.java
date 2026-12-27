package br.com.muxe.core.bukkit.nms;

final class CrackStage {

    static final int NONE = -1;
    static final int LAST = 9;

    private CrackStage() {
    }

    static int visible(int stage) {
        return stage < 0 ? NONE : Math.min(stage, LAST);
    }
}
