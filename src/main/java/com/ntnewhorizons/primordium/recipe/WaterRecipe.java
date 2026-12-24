package com.ntnewhorizons.primordium.recipe;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.item.ItemDrinkware;

/** Two flour and a jug of water. The jug keeps the rest, see ItemDrinkware's container item. */
public class WaterRecipe implements IRecipe {

    private final ItemStack output;
    private final ItemStack flour;

    public WaterRecipe(ItemStack output, ItemStack flour) {
        this.output = output;
        this.flour = flour;
    }

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        int powder = 0;
        int water = 0;
        for (int i = 0; i < grid.getSizeInventory(); i++) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack == null) continue;
            if (stack.isItemEqual(flour)) powder++;
            else if (stack.getItem() instanceof ItemDrinkware && ItemDrinkware.getLiquid(stack) == Liquid.WATER)
                water++;
            else return false;
        }
        return powder == 2 && water == 1;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        return output.copy();
    }

    @Override
    public int getRecipeSize() {
        return 3;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return output;
    }
}
