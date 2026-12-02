package br.com.muxe.core.bukkit.nms;

import br.com.muxe.core.bukkit.title.TitlePackets;
import br.com.muxe.core.bukkit.title.TitleTag;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.v1_8_R3.DataWatcher;
import net.minecraft.server.v1_8_R3.EntityArmorStand;
import net.minecraft.server.v1_8_R3.MathHelper;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityDestroy;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityMetadata;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityTeleport;
import net.minecraft.server.v1_8_R3.PacketPlayOutSpawnEntityLiving;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.Server;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public final class PacketTitleLines implements TitlePackets {

    private static final int CUSTOM_NAME = 2;
    private static final int FIXED_POINT = 32;

    private final Server server;

    public PacketTitleLines(Server server) {
        this.server = server;
    }

    @Override
    public int create() {
        return new EntityArmorStand(((CraftWorld) server.getWorlds().getFirst()).getHandle()).getId();
    }

    @Override
    public void spawn(UUID viewer, int id, TitleTag.Spot spot, String line) {
        Player player = server.getPlayer(viewer);
        if (player == null) {
            return;
        }
        WorldServer world = ((CraftWorld) player.getWorld()).getHandle();
        EntityArmorStand stand = new EntityArmorStand(world, spot.x(), spot.y(), spot.z());
        stand.d(id);
        stand.setInvisible(true);
        stand.setBasePlate(true);
        stand.n(true);
        stand.setCustomName(line);
        stand.setCustomNameVisible(true);
        send(player, new PacketPlayOutSpawnEntityLiving(stand));
    }

    @Override
    public void move(UUID viewer, int id, TitleTag.Spot spot) {
        Player player = server.getPlayer(viewer);
        if (player != null) {
            send(player, new PacketPlayOutEntityTeleport(id, MathHelper.floor(spot.x() * FIXED_POINT), MathHelper.floor(spot.y() * FIXED_POINT),
                MathHelper.floor(spot.z() * FIXED_POINT), (byte) 0, (byte) 0, false));
        }
    }

    @Override
    public void rename(UUID viewer, int id, String line) {
        Player player = server.getPlayer(viewer);
        if (player == null) {
            return;
        }
        DataWatcher watcher = new DataWatcher(null);
        watcher.a(CUSTOM_NAME, line);
        send(player, new PacketPlayOutEntityMetadata(id, watcher, true));
    }

    @Override
    public void destroy(UUID viewer, List<Integer> ids) {
        Player player = server.getPlayer(viewer);
        if (player != null && !ids.isEmpty()) {
            send(player, new PacketPlayOutEntityDestroy(ids.stream().mapToInt(Integer::intValue).toArray()));
        }
    }

    private static void send(Player player, Packet<?> packet) {
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }
}
