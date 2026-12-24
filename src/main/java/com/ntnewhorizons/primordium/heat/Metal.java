package com.ntnewhorizons.primordium.heat;

import java.util.Map;

import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

public enum Metal {

    COPPER("Copper", 1085, 0xE07B4F),
    TIN("Tin", 232, 0xC9D3DC),
    GOLD("Gold", 1064, 0xF7D046),
    BRONZE("Bronze", 950, 0xC58A3C),
    SILVER("Silver", 961, 0xE4EAF0),
    ZINC("Zinc", 420, 0xA9C0C8),
    LEAD("Lead", 328, 0x55607A),
    NICKEL("Nickel", 1453, 0xC8C8A8),
    BLACK_BRONZE("BlackBronze", 1070, 0x6B4A6E),
    BRASS("Brass", 930, 0xD9B84A),
    ROSE_GOLD("RoseGold", 960, 0xEFA28C),
    STERLING_SILVER("SterlingSilver", 950, 0xD8CFC4),
    PEWTER("Pewter", 230, 0x8F959C),
    IRON("Iron", 1535, 0xD0D0D0),
    PIG_IRON("PigIron", 1500, 0x7A6E68),
    STEEL("Steel", 1540, 0x8E99A3),
    BLACK_STEEL("BlackSteel", 1485, 0x3A3A40),
    RED_STEEL("RedSteel", 1540, 0xB03A3A),
    BLUE_STEEL("BlueSteel", 1540, 0x3F5FB5);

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
    private static final Object[][] ALLOYS = { { BRONZE, COPPER, 88, 92, TIN, 8, 12 },
        { BLACK_BRONZE, COPPER, 50, 70, SILVER, 10, 25, GOLD, 10, 25 }, { BRASS, COPPER, 88, 92, ZINC, 8, 12 },
        { ROSE_GOLD, GOLD, 70, 85, COPPER, 15, 30 }, { STERLING_SILVER, SILVER, 60, 80, COPPER, 20, 40 },
        { PEWTER, TIN, 85, 95, LEAD, 5, 15 }, { BLACK_STEEL, STEEL, 50, 70, NICKEL, 15, 25, BLACK_BRONZE, 15, 25 },
        { RED_STEEL, BLACK_STEEL, 50, 55, STEEL, 20, 25, ROSE_GOLD, 10, 15, BRASS, 10, 15 },
        { BLUE_STEEL, BLACK_STEEL, 50, 55, STEEL, 20, 25, BRONZE, 10, 15, STERLING_SILVER, 10, 15 } };

    /** Space nickel has its own name, the plain one can be sifted on Earth */
    public String getOreName() {
        if (this != NICKEL) return dict;
        if (OreDictionary.doesOreNameExist("ingotNickelPure")) return "NickelPure";
        return isCobalt() ? "Cobalt" : dict;
    }

    /** Plain NTM has no nickel anywhere, its cobalt goes into black steel there */
    private boolean isCobalt() {
        return this == NICKEL && OreDictionary.getOres("ingotNickel")
            .isEmpty()
            && OreDictionary.getOres("ingotNickelPure")
                .isEmpty()
            && !OreDictionary.getOres("ingotCobalt")
                .isEmpty();
    }

    public String id() {
        return name().toLowerCase();
    }

    public String getName() {
        return StatCollector.translateToLocal("metal.primordium." + (isCobalt() ? "cobalt" : id()));
    }

    /** Can be cast straight into tool molds */
    public boolean isToolMetal() {
        return this == COPPER || this == BRONZE || this == BLACK_BRONZE;
    }

    /** Anvil needed to work it, -1 when it can't be made into sheets and tools */
    public int anvilTier() {
        switch (this) {
            case BRONZE:
            case BLACK_BRONZE:
            case BRASS:
            case ROSE_GOLD:
            case STERLING_SILVER:
                return 1;
            case IRON:
                return 2;
            case PIG_IRON:
            case STEEL:
                return 3;
            case BLACK_STEEL:
                return 4;
            case RED_STEEL:
            case BLUE_STEEL:
                return 5;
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
