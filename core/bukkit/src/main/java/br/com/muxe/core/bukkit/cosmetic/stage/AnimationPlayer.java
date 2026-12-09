package br.com.muxe.core.bukkit.cosmetic.stage;

import br.com.muxe.core.bukkit.cosmetic.animation.BedAnimation;
import br.com.muxe.core.bukkit.cosmetic.animation.BedFrame;
import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.SceneAnimation;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.Collection;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.logging.Level;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class AnimationPlayer {

    private final Plugin plugin;

    public AnimationPlayer(Plugin plugin) {
        this.plugin = plugin;
    }

    public Playback play(BedAnimation animation, World world, BedFrame bed, Vec breaker, Supplier<Collection<Player>> viewers, Runnable onFinish) {
        return run(animation.id(), world, viewers, onFinish, false,
            (stage, timeline) -> animation.script(bed, breaker, stage, timeline, ThreadLocalRandom.current()));
    }

    public Playback play(SceneAnimation animation, World world, Scene scene, Supplier<Collection<Player>> viewers, Runnable onFinish) {
        return run(animation.id(), world, viewers, onFinish, false,
            (stage, timeline) -> animation.script(scene, stage, timeline, ThreadLocalRandom.current()));
    }

    public Playback playUntilLeft(SceneAnimation animation, World world, Supplier<Scene> scene, Supplier<Collection<Player>> viewers) {
        return run(animation.id(), world, viewers, () -> {
        }, true, (stage, timeline) -> animation.script(scene.get(), stage, timeline, ThreadLocalRandom.current()));
    }

    private Playback run(String id, World world, Supplier<Collection<Player>> viewers, Runnable onFinish, boolean encore,
                         BiConsumer<PacketStage, Timeline> script) {
        PacketStage first = new PacketStage(world, viewers, MountGuard.of(plugin));
        Timeline firstTimeline = new Timeline();
        script.accept(first, firstTimeline);
        Playback playback = new Playback(first, firstTimeline, new PlaybackLifecycle(firstTimeline.length(), encore));
        playback.task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            try {
                int tick = playback.lifecycle.tick();
                switch (playback.lifecycle.next(playback.stage.watched())) {
                    case PLAY -> {
                        playback.stage.tick();
                        playback.timeline.run(tick);
                    }
                    case RESTART -> {
                        playback.stage.close();
                        playback.stage = new PacketStage(world, viewers, MountGuard.of(plugin));
                        playback.timeline = new Timeline();
                        script.accept(playback.stage, playback.timeline);
                        playback.lifecycle.restarted(playback.timeline.length());
                    }
                    case FINISH -> {
                        playback.stage.tick();
                        onFinish.run();
                    }
                    case HOLD -> playback.stage.tick();
                    case CLOSE, DONE -> playback.close();
                }
            } catch (RuntimeException exception) {
                if (playback.lifecycle.stopped() || playback.lifecycle.finished()) {
                    playback.close();
                    return;
                }
                plugin.getLogger().log(Level.WARNING, "Animation " + id + " failed", exception);
                playback.lifecycle.stop();
                onFinish.run();
            }
        }, 0L, 1L);
        return playback;
    }

    public static final class Playback {

        private final PlaybackLifecycle lifecycle;
        private PacketStage stage;
        private Timeline timeline;
        private BukkitTask task;

        private Playback(PacketStage stage, Timeline timeline, PlaybackLifecycle lifecycle) {
            this.stage = stage;
            this.timeline = timeline;
            this.lifecycle = lifecycle;
        }

        public boolean finished() {
            return lifecycle.finished() || lifecycle.stopped() || lifecycle.closed();
        }

        public void cancel() {
            lifecycle.stop();
            stage.dismount();
        }

        private void close() {
            lifecycle.close();
            task.cancel();
            stage.close();
        }
    }
}
