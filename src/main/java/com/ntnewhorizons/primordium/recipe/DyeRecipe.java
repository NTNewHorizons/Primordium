package com.ntnewhorizons.primordium.recipe;

import net.minecraft.block.material.MapColor;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import com.ntnewhorizons.primordium.item.PItems;

/** Clothes and vessels take any dye */
public class DyeRecipe implements IRecipe {

    private static final String[] DYES = { "White", "Orange", "Magenta", "LightBlue", "Yellow", "Lime", "Pink", "Gray",
        "LightGray", "Cyan", "Purple", "Blue", "Brown", "Green", "Red", "Black" };

    private static int color(ItemStack stack) {
        for (int id : OreDictionary.getOreIDs(stack)) for (int i = 0; i < DYES.length; i++) {
            if (OreDictionary.getOreName(id)
                .equals("dye" + DYES[i])) return MapColor.getMapColorForBlockColored(i).colorValue;
        }
        return -1;
    }

    private static boolean takesDye(Item item) {
        if (item == PItems.vessel) return true;
        for (Item[] set : PItems.clothes.values()) for (Item piece : set) if (piece == item) return true;
        return false;
    }

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return getCraftingResult(grid) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack thing = null;
        int color = -1;
        for (int i = 0; i < grid.getSizeInventory(); i++) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack == null) continue;
            if (takesDye(stack.getItem())) {
                if (thing != null) return null;
                thing = stack;
            } else {
                if (color >= 0 || color(stack) < 0) return null;
                color = color(stack);
            }
        }
        if (thing == null || color < 0) return null;
        ItemStack out = thing.copy();
        out.stackSize = 1;
        if (!out.hasTagCompound()) out.stackTagCompound = new NBTTagCompound();
        out.stackTagCompound.setInteger("color", color);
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
