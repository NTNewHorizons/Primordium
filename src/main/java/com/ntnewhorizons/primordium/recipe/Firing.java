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
            if (ItemVessel.getMetal(vessel) == null && !ItemVessel.melt(vessel)) ItemHeat.clear(vessel);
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
        FIRED.put("large_vessel", new ItemStack(PBlocks.largeVessel));
        FIRED.put("bowl", new ItemStack(Items.bowl));
        FIRED.put("flower_pot", new ItemStack(Items.flower_pot));
        FIRED.put("brick", new ItemStack(Items.brick));
        FIRED.put("spindle_head", new ItemStack(PItems.material.get("spindle_head")));
        FIRED.put("roof_tile", new ItemStack(PItems.material.get("roof_tile")));
        FIRED.put("blowpipe", new ItemStack(PItems.blowpipe));
        FIRED.put("pot", new ItemStack(PBlocks.pot));
        FIRED.put("crucible", new ItemStack(PBlocks.crucible));
        FIRED.put("fire_brick", new ItemStack(PItems.material.get("fire_brick")));
    }
}
