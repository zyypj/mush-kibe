package br.com.muxe.core.bukkit.title;

import java.util.Locale;
import java.util.function.Predicate;

public enum TitleAccess {
    EVERYONE(""),
    VIP("muxe.cosmetic.vip"),
    ULTRA("muxe.cosmetic.ultra"),
    ULTRA_PLUS("muxe.cosmetic.ultraplus");

    public static final String ALL_PERMISSION = "muxe.cosmetic.all";

    private final String permission;

    TitleAccess(String permission) {
        this.permission = permission;
    }

    public String permission() {
        return permission;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    public boolean grants(Predicate<String> hasPermission) {
        return this == EVERYONE || hasPermission.test(ALL_PERMISSION) || hasPermission.test(permission);
    }

    public static TitleAccess parse(String value) {
        return valueOf(value.toUpperCase(Locale.ROOT).replace('-', '_'));
    }
}
