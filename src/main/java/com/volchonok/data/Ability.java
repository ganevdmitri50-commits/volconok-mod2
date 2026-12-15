package com.volchonok.data;

import com.volchonok.VolchonokMod;

import javax.annotation.Nullable;
import java.util.Locale;

/**
 * Способности оборотня. minLevel - уровень, с которого способность открывается,
 * cooldown - задержка между использованиями (в тиках).
 */
public enum Ability {
    TRANSFORM(1, 60),
    CLAWS(2, 10),
    VISION(3, 10),
    STRENGTH(4, 10),
    REGEN(5, 10),
    ROAR(6, 200);

    public final int minLevel;
    public final int cooldown;

    Ability(int minLevel, int cooldown) {
        this.minLevel = minLevel;
        this.cooldown = cooldown;
    }

    public String translationKey() {
        return "ability." + VolchonokMod.MODID + "." + name().toLowerCase(Locale.ROOT);
    }

    @Nullable
    public static Ability byId(int id) {
        Ability[] all = values();
        return id >= 0 && id < all.length ? all[id] : null;
    }
}
