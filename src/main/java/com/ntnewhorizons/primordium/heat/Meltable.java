package com.ntnewhorizons.primordium.heat;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class Meltable {

    public static final int SMALL_ORE = 25;

    public final Metal metal;
    public final int units;

    private Meltable(Metal metal, int units) {
        this.metal = metal;
        this.units = units;
    }

    /** What one item melts into, by its ore dictionary name so every mod's copper counts */
    public static Meltable of(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return null;
        for (int id : OreDictionary.getOreIDs(stack)) {
            String name = OreDictionary.getOreName(id);
            for (Metal metal : Metal.values()) {
                String ore = metal.dict;
                if (!name.endsWith(ore)) continue;
                String prefix = name.substring(0, name.length() - ore.length());
                if (metal == Metal.IRON && isRaw(prefix)) continue;
                int units = unitsOf(prefix);
                if (units > 0) return new Meltable(metal, units);
            }
        }
        return null;
    }

    /** Raw iron has to go through the bloomery */
    private static boolean isRaw(String prefix) {
        return prefix.equals("ore") || prefix.equals("oreSmall") || prefix.equals("dust") || prefix.equals("nugget");
    }

    private static int unitsOf(String prefix) {
        switch (prefix) {
            case "ore":
            case "ingot":
            case "dust":
                return Metal.INGOT;
            case "oreSmall":
                return SMALL_ORE;
            case "nugget":
                return Metal.INGOT / 9;
            case "ingotDouble":
            case "sheet":
                return Metal.INGOT * 2;
            case "sheetDouble":
                return Metal.INGOT * 4;
            default:
                return 0;
        }
    }
}
