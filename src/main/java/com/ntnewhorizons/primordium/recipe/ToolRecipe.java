package com.ntnewhorizons.primordium.recipe;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.item.ItemToolHead;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.Quality;

/** Head and stick, the forging quality goes over to the tool */
public class ToolRecipe implements IRecipe {

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return getCraftingResult(grid) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack head = null;
        boolean handle = false;
        for (int i = 0; i < grid.getSizeInventory(); i++) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack == null) continue;
            if (stack.getItem() instanceof ItemToolHead && head == null) head = stack;
            else if ((stack.getItem() == Items.stick || stack.getItem() == Items.bone) && !handle) handle = true;
            else return null;
        }
        if (head == null || !handle) return null;
        net.minecraft.item.Item tool = PItems.tools.get(ItemToolHead.material(head))
            .get(((ItemToolHead) head.getItem()).type);
        if (tool == null) return null;
        ItemStack out = new ItemStack(tool);
        Quality.set(out, Quality.get(head));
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
