package br.com.muxe.minigame.duels.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class FadingBlocks<B, I> {

    private final BlockFade fade;
    private final Effects<B, I> effects;
    private final List<Placed<B, I>> placed = new ArrayList<>();
    private int lastCrackId;

    public FadingBlocks(BlockFade fade, Effects<B, I> effects) {
        this.fade = fade;
        this.effects = effects;
    }

    public void place(UUID owner, B block, I item) {
        place(owner, block, item, 0);
    }

    public void place(UUID owner, B block, I item, int age) {
        lastCrackId--;
        placed.add(new Placed<>(owner, block, item, lastCrackId, age));
    }

    public void hasten(B block, int age) {
        find(block).ifPresent(entry -> entry.age = Math.max(entry.age, age));
    }

    public boolean standing(B block) {
        return find(block).isPresent();
    }

    public void crush(B block) {
        find(block).ifPresent(this::remove);
    }

    public void forgetOwner(UUID owner) {
        placed.stream().filter(entry -> owner.equals(entry.owner)).forEach(entry -> entry.owner = null);
    }

    public void tick() {
        for (Placed<B, I> entry : List.copyOf(placed)) {
            entry.age++;
            if (fade.over(entry.age)) {
                placed.remove(entry);
                if (entry.standing) {
                    remove(entry);
                }
                if (entry.owner != null) {
                    effects.giveBack(entry.owner, entry.item);
                }
                continue;
            }
            int stage = fade.stage(entry.age);
            if (entry.standing && stage != entry.stage) {
                entry.stage = stage;
                effects.crack(entry.block, entry.crackId, stage);
            }
        }
    }

    private Optional<Placed<B, I>> find(B block) {
        return placed.stream().filter(entry -> entry.standing && entry.block.equals(block)).findFirst();
    }

    private void remove(Placed<B, I> entry) {
        entry.standing = false;
        effects.remove(entry.block, entry.crackId);
    }

    public interface Effects<B, I> {

        void crack(B block, int crackId, int stage);

        void remove(B block, int crackId);

        void giveBack(UUID owner, I item);
    }

    private static final class Placed<B, I> {

        private final B block;
        private final I item;
        private final int crackId;
        private UUID owner;
        private int age;
        private int stage = BlockFade.NO_CRACK;
        private boolean standing = true;

        private Placed(UUID owner, B block, I item, int crackId, int age) {
            this.owner = owner;
            this.block = block;
            this.item = item;
            this.crackId = crackId;
            this.age = age;
        }
    }
}
