package br.com.muxe.minigame.duels.kit;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.Optional;
import org.bukkit.Color;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public record KitItem(ItemBuilder item, boolean teamColored, Optional<ArmorPiece> armorSlot) {

    public KitItem(ItemBuilder item, boolean teamColored) {
        this(item, teamColored, Optional.empty());
    }

    public static KitItem from(ConfigurationSection section) {
        return new KitItem(ItemBuilder.from(section), section.getBoolean("team-color", false), ArmorPiece.find(section.getString("armor-slot", "")));
    }

    public ItemStack build(TeamColor team) {
        if (!teamColored || team == null) {
            return item.build();
        }
        if (item.material().name().startsWith("LEATHER_")) {
            return item.color(Color.fromRGB(team.rgb())).build();
        }
        return item.data(team.woolData()).build();
    }

    public Optional<ArmorPiece> armorPiece() {
        return armorSlot.or(() -> ArmorPiece.ofMaterial(material()));
    }

    public String material() {
        return item.material().name();
    }
}
