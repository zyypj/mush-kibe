package br.com.muxe.minigame.duels.match.blocksumo;

import br.com.muxe.core.bukkit.effect.ColoredDust;
import br.com.muxe.core.bukkit.effect.ParticleColor;
import br.com.muxe.core.bukkit.text.ActionBar;
import br.com.muxe.minigame.api.match.Participant;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.duels.game.blocksumo.GoldHold;
import br.com.muxe.minigame.duels.game.blocksumo.ParticleRing;
import br.com.muxe.minigame.duels.match.DuelMatch;
import br.com.muxe.minigame.duels.settings.DuelSounds;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

final class GoldColumn {

    private static final int TICKS_PER_SECOND = 20;
    private static final int TEXT_EVERY_TICKS = 2;
    private static final int DUST_PER_TICK = 5;
    private static final double RISE_PER_TICK = 1.0 / 30;
    private static final double LOWEST_DUST = 0.1;

    private final MatchRuntime<DuelMatch> runtime;
    private final Block gold;
    private final GoldHold hold;
    private final DuelSounds sounds;
    private final ParticleRing ring = new ParticleRing(1.0);

    GoldColumn(MatchRuntime<DuelMatch> runtime, Block gold, int seconds, DuelSounds sounds) {
        this.runtime = runtime;
        this.gold = gold;
        this.hold = new GoldHold(seconds);
        this.sounds = sounds;
    }

    boolean covers(Block block) {
        return block.getX() == gold.getX() && block.getZ() == gold.getZ() && block.getY() > gold.getY();
    }

    void tick() {
        if (!hold.enabled()) {
            return;
        }
        List<UUID> onGold = runtime.onlinePlayers().stream()
            .filter(player -> runtime.match().isAlive(player.getUniqueId()) && covers(player.getLocation().getBlock()))
            .map(Player::getUniqueId).toList();
        if (!hold.tick(onGold)) {
            return;
        }
        hold.holder().flatMap(runtime::player).ifPresent(this::show);
        if (hold.won()) {
            Optional<TeamColor> winner = hold.holder().flatMap(runtime.match()::player).map(Participant::team);
            runtime.end(winner);
        }
    }

    private void show(Player holder) {
        int ticks = hold.heldTicks();
        if (ticks % TEXT_EVERY_TICKS == 1) {
            String separator = runtime.message(holder.getUniqueId(), "decimal-separator");
            ActionBar.send(holder, runtime.message(holder.getUniqueId(), "gold-held", "seconds", hold.left(separator)));
        }
        if (ticks % TICKS_PER_SECOND == 1) {
            DuelSounds.play(sounds.goldHeld(), holder);
        }
        ParticleColor color = runtime.match().player(holder.getUniqueId()).map(Participant::team)
            .map(team -> ParticleColor.ofRgb(team.rgb())).orElse(ParticleColor.WHITE);
        for (int dust = 0; dust < DUST_PER_TICK; dust++) {
            ColoredDust.show(runtime.onlinePlayers(),
                holder.getLocation().add(ring.x(ticks), LOWEST_DUST + ticks * RISE_PER_TICK, ring.z(ticks)), color);
        }
    }
}
