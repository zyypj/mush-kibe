package br.com.muxe.core.bukkit.nms;

import net.minecraft.server.v1_8_R3.EntityTNTPrimed;
import net.minecraft.server.v1_8_R3.World;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;

public final class PrimedTnt {

    private PrimedTnt() {
    }

    public static TNTPrimed spawn(Location place, Player owner, int fuseTicks, float yield) {
        World world = ((CraftWorld) place.getWorld()).getHandle();
        EntityTNTPrimed handle = new EntityTNTPrimed(place, world, place.getX(), place.getY(), place.getZ(), ((CraftPlayer) owner).getHandle());
        TNTPrimed tnt = (TNTPrimed) handle.getBukkitEntity();
        tnt.setFuseTicks(fuseTicks);
        tnt.setYield(yield);
        world.addEntity(handle);
        return tnt;
    }
}
