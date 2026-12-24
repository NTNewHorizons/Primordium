package com.ntnewhorizons.primordium.tile;

import net.minecraft.init.Items;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.item.ItemMold;
import com.ntnewhorizons.primordium.item.ItemVessel;
import com.ntnewhorizons.primordium.recipe.Recipes;

/** Slots 0-3 fuel, 4 item in the fire, 5 result */
public class TileFirepit extends TileFire {

    public static final int INPUT = 4;
    public static final int OUTPUT = 5;

    public TileFirepit() {
        super(6, 4);
        burnLeft = 1200;
        burnTotal = 1200;
        fuelTemp = 600;
    }

    @Override
    public int getFuelTemp(ItemStack stack) {
        if (Recipes.isLog(stack)) return 700;
        return stack != null && stack.getItem() == Items.stick ? 600 : 0;
    }

    @Override
    protected int getBurnTime(ItemStack stack) {
        return stack.getItem() == Items.stick ? 200 : 1600;
    }

    @Override
    protected int getHeatedTemp() {
        return 700;
    }

    @Override
    protected int getHeatPerTick() {
        return 25;
    }

    @Override
    protected boolean canBurn() {
        return !(worldObj.isRaining() && worldObj.canLightningStrikeAt(xCoord, yCoord + 1, zCoord));
    }

    public static ItemStack getCooked(ItemStack stack) {
        if (stack == null) return null;
        if (stack.getItem() == Items.stick) return new ItemStack(com.ntnewhorizons.primordium.block.PBlocks.torch, 2);
        ItemStack out = FurnaceRecipes.smelting()
            .getSmeltingResult(stack);
        return out != null && out.getItem() instanceof ItemFood ? out : null;
    }

    @Override
    protected void work() {
        ItemStack input = slots[INPUT];
        if (input == null) return;
        ItemStack cooked = getCooked(input);
        if (cooked == null && !Recipes.isIngot(input)
            && !(input.getItem() instanceof ItemVessel)
            && !(input.getItem() instanceof ItemMold)) return;
        float heat = ItemHeat.heat(input, temp, 2F);
        if (input.getItem() instanceof ItemVessel) {
            ItemVessel.melt(input);
            return;
        }
        if (cooked == null || heat < 200) return;

        if (slots[OUTPUT] == null) slots[OUTPUT] = cooked.copy();
        else if (slots[OUTPUT].isItemEqual(cooked)
            && slots[OUTPUT].stackSize + cooked.stackSize <= cooked.getMaxStackSize())
            slots[OUTPUT].stackSize += cooked.stackSize;
        else return;
        ItemHeat.set(input, 100);
        if (--input.stackSize <= 0) slots[INPUT] = null;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot != OUTPUT && super.isItemValidForSlot(slot, stack);
    }
}
