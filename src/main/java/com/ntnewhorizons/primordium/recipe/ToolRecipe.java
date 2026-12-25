package com.ntnewhorizons.primordium.recipe;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.ntnewhorizons.primordium.item.ItemToolHead;
import com.ntnewhorizons.primordium.item.Quality;

/** Head and stick, the forging quality goes over to the tool */
public class ToolRecipe extends ShapelessOreRecipe {

    public ToolRecipe(Item tool, ItemStack head, Object handle) {
        super(tool, head, handle);
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack out = super.getCraftingResult(grid);
        for (int i = 0; i < grid.getSizeInventory(); i++) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack != null && stack.getItem() instanceof ItemToolHead) Quality.set(out, Quality.get(stack));
        }
        return out;
    }
}
