package com.ntnewhorizons.primordium.tile;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.ntnewhorizons.primordium.block.IAnvil;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.IPrimTool;
import com.ntnewhorizons.primordium.item.ItemToolHead;
import com.ntnewhorizons.primordium.item.Quality;
import com.ntnewhorizons.primordium.item.ToolType;
import com.ntnewhorizons.primordium.recipe.AnvilRecipe;
import com.ntnewhorizons.primordium.recipe.Recipes;

public class TileAnvil extends TileInv {

    public static final int INPUT = 0;
    public static final int HAMMER = 1;
    public static final int OUTPUT = 2;
    public static final int WELD = 3;
    public static final int FLUX = 4;

    public int plan;
    public int work;
    public int moves;
    public int last = -1;
    public int second = -1;
    private ItemStack working;

    public TileAnvil() {
        super(5);
    }

    public int getTier() {
        return getBlockType() instanceof IAnvil ? ((IAnvil) getBlockType()).getTier() : 0;
    }

    public AnvilRecipe getRecipe() {
        List<AnvilRecipe> list = AnvilRecipe.forInput(slots[INPUT]);
        return list.isEmpty() ? null : list.get(Math.floorMod(plan, list.size()));
    }

    public void changePlan(int by) {
        plan += by;
        reset();
    }

    private void reset() {
        work = 0;
        moves = 0;
        last = -1;
        second = -1;
        markDirty();
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        super.setInventorySlotContents(slot, stack);
        if (slot != INPUT || worldObj == null || worldObj.isRemote) return;
        if (stack == null || working == null || !stack.isItemEqual(working)) reset();
        working = stack == null ? null : stack.copy();
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        ItemStack out = super.decrStackSize(slot, amount);
        if (slot == INPUT && slots[INPUT] == null) reset();
        return out;
    }

    public static boolean isHammer(ItemStack stack) {
        return stack != null && stack.getItem() instanceof IPrimTool
            && ((IPrimTool) stack.getItem()).getType() == ToolType.HAMMER;
    }

    public boolean isHotEnough(AnvilRecipe recipe) {
        return recipe != null && ItemHeat.get(slots[INPUT]) >= recipe.workingTemp();
    }

    public void hit(int move, EntityPlayer player) {
        AnvilRecipe recipe = getRecipe();
        if (recipe == null || recipe.tier > getTier() || !isHammer(slots[HAMMER]) || !isHotEnough(recipe)) return;
        int next = work + AnvilRecipe.MOVES[move];
        if (next < 0 || next > AnvilRecipe.LIMIT) return;

        work = next;
        moves++;
        second = last;
        last = move;
        slots[HAMMER].damageItem(1, player);
        if (slots[HAMMER].stackSize <= 0) slots[HAMMER] = null;
        worldObj.playSoundEffect(
            xCoord + 0.5,
            yCoord + 0.8,
            zCoord + 0.5,
            "random.anvil_land",
            0.35F,
            1.2F + worldObj.rand.nextFloat() * 0.3F);
        markDirty();

        int target = recipe.target(worldObj);
        if (work == target && AnvilRecipe.fits(recipe.last, last)
            && second >= 0
            && AnvilRecipe.fits(recipe.second, second)) finish(recipe, target);
    }

    /** Joins the piece on the anvil with the one next to it */
    public void weld(EntityPlayer player) {
        ItemStack a = slots[INPUT];
        ItemStack b = slots[WELD];
        ItemStack out = AnvilRecipe.weld(a, b);
        if (out == null || !Recipes.isFlux(slots[FLUX]) || !isHammer(slots[HAMMER]) || slots[OUTPUT] != null) return;
        Metal metal = AnvilRecipe.weldMetal(a);
        float hot = metal.melting * 0.75F;
        if (metal.anvilTier() - 1 > getTier() || ItemHeat.get(a) < hot || ItemHeat.get(b) < hot) return;
        ItemHeat.set(out, ItemHeat.get(a));
        slots[OUTPUT] = out;
        for (int slot : new int[] { INPUT, WELD, FLUX }) if (--slots[slot].stackSize <= 0) slots[slot] = null;
        slots[HAMMER].damageItem(1, player);
        if (slots[HAMMER].stackSize <= 0) slots[HAMMER] = null;
        worldObj.playSoundEffect(xCoord + 0.5, yCoord + 0.8, zCoord + 0.5, "random.anvil_use", 0.4F, 1.1F);
        reset();
    }

    /** A trip hammer forges by itself, but only modestly */
    public void finishByMachine() {
        AnvilRecipe recipe = getRecipe();
        if (recipe == null || recipe.tier > getTier()) return;
        int target = recipe.target(worldObj);
        moves = recipe.minimumMoves(target) * 9;
        finish(recipe, target);
    }

    private void finish(AnvilRecipe recipe, int target) {
        ItemStack out = recipe.output.copy();
        if (out.getMaxStackSize() == 1 || out.getItem() instanceof ItemToolHead)
            Quality.set(out, AnvilRecipe.quality(moves, recipe.minimumMoves(target)));
        ItemHeat.set(out, ItemHeat.get(slots[INPUT]));

        if (slots[OUTPUT] != null) {
            boolean same = slots[OUTPUT].getItem() == out.getItem()
                && slots[OUTPUT].getItemDamage() == out.getItemDamage()
                && Quality.get(slots[OUTPUT]) == Quality.get(out);
            if (!same || slots[OUTPUT].stackSize + out.stackSize > out.getMaxStackSize()) return;
            slots[OUTPUT].stackSize += out.stackSize;
        } else {
            slots[OUTPUT] = out;
        }
        slots[INPUT].stackSize -= recipe.count;
        if (slots[INPUT].stackSize <= 0) slots[INPUT] = null;
        reset();
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot == HAMMER ? isHammer(stack) : slot == FLUX ? Recipes.isFlux(stack) : slot != OUTPUT;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        plan = nbt.getInteger("plan");
        work = nbt.getInteger("work");
        moves = nbt.getInteger("moves");
        last = nbt.getInteger("last");
        second = nbt.getInteger("second");
        working = slots[INPUT] == null ? null : slots[INPUT].copy();
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("plan", plan);
        nbt.setInteger("work", work);
        nbt.setInteger("moves", moves);
        nbt.setInteger("last", last);
        nbt.setInteger("second", second);
    }
}
