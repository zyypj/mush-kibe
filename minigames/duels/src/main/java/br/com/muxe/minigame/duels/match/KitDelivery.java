package br.com.muxe.minigame.duels.match;

import br.com.muxe.minigame.duels.kit.Kit;
import br.com.muxe.minigame.duels.kit.KitItem;
import br.com.muxe.minigame.duels.kit.KitLayout;
import br.com.muxe.minigame.duels.mode.FamilyRules;
import br.com.muxe.minigame.engine.team.TeamColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class KitDelivery {

    private static final int FOREVER = Integer.MAX_VALUE;

    private KitDelivery() {
    }

    public static void give(Player player, Kit kit, KitLayout layout, TeamColor team, FamilyRules rules) {
        PlayerInventory inventory = player.getInventory();
        inventory.clear();
        inventory.setArmorContents(new ItemStack[4]);
        for (KitItem piece : kit.armor()) {
            ItemStack item = piece.build(team);
            String material = item.getType().name();
            if (material.endsWith("_HELMET")) {
                inventory.setHelmet(item);
            } else if (material.endsWith("_CHESTPLATE")) {
                inventory.setChestplate(item);
            } else if (material.endsWith("_LEGGINGS")) {
                inventory.setLeggings(item);
            } else if (material.endsWith("_BOOTS")) {
                inventory.setBoots(item);
            }
        }
        kit.arranged(layout).forEach((slot, item) -> inventory.setItem(slot, item.build(team)));
        for (PotionEffect active : player.getActivePotionEffects()) {
            player.removePotionEffect(active.getType());
        }
        for (FamilyRules.Effect effect : rules.effects()) {
            PotionEffectType type = PotionEffectType.getByName(effect.type());
            if (type != null) {
                player.addPotionEffect(new PotionEffect(type, FOREVER, effect.amplifier(), false, false), true);
            }
        }
        player.setMaximumNoDamageTicks(rules.hitDelayTicks());
        player.updateInventory();
    }
}
