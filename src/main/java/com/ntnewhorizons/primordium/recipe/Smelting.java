package com.ntnewhorizons.primordium.recipe;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

import com.ntnewhorizons.primordium.Config;

import cpw.mods.fml.common.registry.GameRegistry;

/** The normal, bricked and slab furnaces don't get hot enough for iron, better ones and the smeltery do */
public class Smelting {

    private static final String[][] WEAK = { { "minecraft", "furnace" }, { "hbm", "tile.machine_furnace_brick_off" },
        { "TConstruct", "FurnaceSlab" } };

    public static boolean isTooHard(ItemStack stack) {
        // old tools may still turn into nuggets
        if (!Config.furnaceRefusesIron || stack == null || stack.isItemStackDamageable()) return false;
        ItemStack out = FurnaceRecipes.smelting()
            .getSmeltingResult(stack);
        return Recipes.isOre(out, "ingotIron") || Recipes.isOre(out, "nuggetIron");
    }

    public static boolean isWeakFurnace(ItemStack stack) {
        if (!Config.furnaceRefusesIron || stack == null) return false;
        for (String[] id : WEAK) {
            Item furnace = GameRegistry.findItem(id[0], id[1]);
            if (furnace != null && furnace == stack.getItem()) return true;
        }
        return false;
    }
}
