package com.ntnewhorizons.primordium.heat;

import java.util.Map;

import net.minecraft.util.StatCollector;

public enum Metal {

    COPPER("Copper", 1085, 0xE07B4F),
    TIN("Tin", 232, 0xC9D3DC),
    GOLD("Gold", 1064, 0xF7D046),
    BRONZE("Bronze", 950, 0xC58A3C),
    ZINC("Zinc", 420, 0xA9C0C8),
    LEAD("Lead", 328, 0x55607A),
    IRON("Iron", 1535, 0xD0D0D0),
    PIG_IRON("PigIron", 1500, 0x7A6E68),
    STEEL("Steel", 1540, 0x8E99A3);

    /** Units in one ingot */
    public static final int INGOT = 100;

    public final String dict;
    public final int melting;
    public final int color;

    Metal(String dict, int melting, int color) {
        this.dict = dict;
        this.melting = melting;
        this.color = color;
    }

    /** Parts of an alloy as metal, least percent, most percent */
    private static final Object[][] ALLOYS = { { BRONZE, COPPER, 88, 92, TIN, 8, 12 } };

    public String id() {
        return name().toLowerCase();
    }

    public String getName() {
        return StatCollector.translateToLocal("metal.primordium." + id());
    }

    /** Can be cast straight into tool molds */
    public boolean isToolMetal() {
        return this == COPPER || this == BRONZE;
    }

    /** Anvil needed to work it, -1 when it can't be made into sheets and tools */
    public int anvilTier() {
        switch (this) {
            case BRONZE:
                return 1;
            case IRON:
                return 2;
            case PIG_IRON:
            case STEEL:
                return 3;
            default:
                return 0;
        }
    }

    public static Metal byName(String name) {
        for (Metal metal : values()) if (metal.dict.equals(name)) return metal;
        return null;
    }

    public static Object[][] alloys() {
        return ALLOYS;
    }

    /** The metal a mix turns into, or null when the ratio is wrong */
    public static Metal mix(Map<Metal, Integer> parts) {
        if (parts.isEmpty()) return null;
        if (parts.size() == 1) return parts.keySet()
            .iterator()
            .next();
        for (Object[] alloy : ALLOYS) {
            Metal result = (Metal) alloy[0];
            // an alloy may already be in there, it counts as its own middle recipe
            if (fits(alloy, parts, 0)) return result;
            if (parts.containsKey(result) && fits(alloy, parts, parts.get(result))) return result;
        }
        return null;
    }

    private static boolean fits(Object[] alloy, Map<Metal, Integer> parts, int ready) {
        int total = 0;
        for (int amount : parts.values()) total += amount;
        int known = ready;
        for (int i = 1; i < alloy.length; i += 3) {
            int amount = parts.getOrDefault(alloy[i], 0);
            known += amount;
            float middle = ((Integer) alloy[i + 1] + (Integer) alloy[i + 2]) / 200F;
            float percent = (amount + ready * middle) * 100F / total;
            if (percent < (Integer) alloy[i + 1] - 0.5F || percent > (Integer) alloy[i + 2] + 0.5F) return false;
        }
        return known == total;
    }
}
