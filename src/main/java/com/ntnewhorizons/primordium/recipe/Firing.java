package com.ntnewhorizons.primordium.recipe;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.item.ItemVessel;
import com.ntnewhorizons.primordium.item.PItems;

public class Firing {

    public static final int KILN_HEAT = 1200;

    public static boolean accepts(ItemStack stack) {
        return stack != null && (stack.getItem() == PItems.unfired || stack.getItem() == PItems.vessel);
    }

    public static ItemStack fire(ItemStack stack) {
        if (stack.getItem() == PItems.vessel) {
            ItemStack vessel = stack.copy();
            ItemHeat.set(vessel, KILN_HEAT);
            if (!ItemVessel.melt(vessel) && ItemVessel.getMetal(vessel) == null) ItemHeat.clear(vessel);
            return vessel;
        }
        if (stack.getItem() != PItems.unfired) return stack;
        return FIRED.get(PItems.unfired.name(stack))
            .copy();
    }

    /** What each unfired piece becomes */
    public static final java.util.Map<String, ItemStack> FIRED = new java.util.LinkedHashMap<>();

    public static void register() {
        FIRED.put("vessel", new ItemStack(PItems.vessel));
        FIRED.put("pan", new ItemStack(PItems.pan));
        for (int i = 0; i <= com.ntnewhorizons.primordium.item.ToolType.values().length; i++)
            FIRED.put("mold_" + com.ntnewhorizons.primordium.item.ItemMold.name(i), new ItemStack(PItems.mold, 1, i));
        FIRED.put("jug", new ItemStack(PItems.jug));
        FIRED.put("bowl", new ItemStack(Items.bowl));
        FIRED.put("brick", new ItemStack(Items.brick));
        FIRED.put("pot", new ItemStack(PItems.pot));
        FIRED.put("crucible", new ItemStack(PBlocks.crucible));
        if (!Recipes.hasNtm()) FIRED.put("fire_brick", new ItemStack(PItems.material.get("fire_brick")));
    }
}
