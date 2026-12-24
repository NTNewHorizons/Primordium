package com.ntnewhorizons.primordium.food;

import net.minecraft.util.StatCollector;

/** Everything a barrel or a jug can hold. Water given and alcohol are per 250 mB. */
public enum Liquid {

    WATER(0x3F60E0, 5, 0),
    SALT_WATER(0x4F80C0, -2, 0),
    LIMEWATER(0xD8E0D8, 0, 0),
    TANNIN(0x6A4020, 0, 0),
    BRINE(0xC8D8C0, -3, 0),
    LYE(0xE8E8C0, 0, 0),
    VINEGAR(0xE0C890, 0, 0),
    MILK(0xF8F8F8, 4, 0),
    OLIVE_OIL(0xA8A830, 0, 0),
    BEER(0xD8A030, 4, 1500),
    CIDER(0xE0B050, 4, 1500),
    MEAD(0xF0C040, 4, 1500),
    WINE(0x801838, 3, 2400),
    SAKE(0xE8F0E0, 3, 2400),
    SUGAR_WASH(0xE0D0A0, 1, 600),
    POTATO_MASH(0xD0C0A0, 1, 600),
    AGAVE_MASH(0xA8C080, 1, 600),
    WHISKEY(0xB86818, 1, 6000),
    BRANDY(0xA04818, 1, 6000),
    RUM(0x703010, 1, 6000),
    VODKA(0xE8F0F8, 1, 6000),
    TEQUILA(0xD8C878, 1, 6000);

    public final int color;
    public final float water;
    public final int alcohol;

    Liquid(int color, float water, int alcohol) {
        this.color = color;
        this.water = water;
        this.alcohol = alcohol;
    }

    public String getName() {
        return StatCollector.translateToLocal("liquid.primordium." + name().toLowerCase());
    }

    public static Liquid of(int id) {
        return id >= 0 && id < values().length ? values()[id] : null;
    }

    public static Liquid distilled(Liquid from) {
        if (from == null) return null;
        switch (from) {
            case BEER:
                return WHISKEY;
            case WINE:
            case CIDER:
                return BRANDY;
            case SUGAR_WASH:
                return RUM;
            case POTATO_MASH:
                return VODKA;
            case AGAVE_MASH:
                return TEQUILA;
            case SALT_WATER:
                return WATER;
            default:
                return null;
        }
    }
}
