package com.ntnewhorizons.primordium.food;

import net.minecraft.util.StatCollector;

/** Everything a barrel or a jug can hold. Water given is per 250 mB. */
public enum Liquid {

    WATER(0x3F60E0, 5),
    SALT_WATER(0x4F80C0, -2),
    LIMEWATER(0xD8E0D8, 0),
    TANNIN(0x6A4020, 0);

    public final int color;
    public final float water;

    Liquid(int color, float water) {
        this.color = color;
        this.water = water;
    }

    public String getName() {
        return StatCollector.translateToLocal("liquid.primordium." + name().toLowerCase());
    }

    public static Liquid of(int id) {
        return id >= 0 && id < values().length ? values()[id] : null;
    }
}
