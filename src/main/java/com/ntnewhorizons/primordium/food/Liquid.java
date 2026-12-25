package com.ntnewhorizons.primordium.food;

import net.minecraft.util.StatCollector;

/** Everything a barrel or a jug can hold. */
public enum Liquid {

    WATER(0x3F60E0),
    SALT_WATER(0x4F80C0),
    LIMEWATER(0xD8E0D8),
    TANNIN(0x6A4020);

    public final int color;

    Liquid(int color) {
        this.color = color;
    }

    public String getName() {
        return StatCollector.translateToLocal("liquid.primordium." + name().toLowerCase());
    }

    public static Liquid of(int id) {
        return id >= 0 && id < values().length ? values()[id] : null;
    }
}
