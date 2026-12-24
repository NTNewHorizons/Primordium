package com.ntnewhorizons.primordium.recipe;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.food.FoodRot;
import com.ntnewhorizons.primordium.item.PItems;

/** Salt on food, or food into a jar */
public class KeepRecipe implements IRecipe {

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return getCraftingResult(grid) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack food = null;
        FoodRot.Kept way = null;
        for (int i = 0; i < grid.getSizeInventory(); i++) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack == null) continue;
            if (stack.getItem() == PItems.material.get("salt") && way == null) way = FoodRot.Kept.SALTED;
            else if (stack.getItem() == PItems.jar && way == null) way = FoodRot.Kept.JARRED;
            else if (FoodRot.rots(stack) && food == null && !FoodRot.isRotten(stack)) food = stack;
            else return null;
        }
        if (food == null || way == null || FoodRot.has(food, way)) return null;
        ItemStack out = food.copy();
        out.stackSize = 1;
        FoodRot.keep(out, way);
        return out;
    }

    @Override
    public int getRecipeSize() {
        return 2;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return null;
    }
}
