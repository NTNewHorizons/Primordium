package com.ntnewhorizons.primordium.tile;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.ntnewhorizons.primordium.block.BlockTile;
import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.item.ItemDrinkware;
import com.ntnewhorizons.primordium.item.ItemMold;
import com.ntnewhorizons.primordium.item.ItemVessel;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.recipe.Cooking;
import com.ntnewhorizons.primordium.recipe.Recipes;

/**
 * TFC Modern's firepit. Logs lie in slots 0-3 and move down as the lowest burns. What 4-8 are depends on what stands
 * over the fire: one input and two outputs, five places on the grill, or five in the pot.
 */
public class TileCampfire extends TileFire implements IShowItems {

    public static final int FUEL = 4;
    public static final int INPUT = 4;
    public static final int OUTPUT = 5;
    public static final int LAST = 8;

    public static final int OPEN = 0;
    public static final int GRILL = 1;
    public static final int POT = 2;

    public static final int POT_MAX = 1000;
    private static final int BOILING = 300;
    private static final int ROASTED = 200;
    private static final int LOG_TEMP = 730;
    private static final int LOG_TIME = 1750;
    private static final int COOK_TIME = 600;

    public Liquid liquid;
    public int amount;
    public int boiled;
    private int look = -1;
    private boolean changed = true;
    private Cooking.PotRecipe recipe;

    public TileCampfire() {
        super(9, FUEL);
    }

    public int getTop() {
        return worldObj.getBlockMetadata(xCoord, yCoord, zCoord) >> 2;
    }

    @Override
    public boolean isLit() {
        return (worldObj.getBlockMetadata(xCoord, yCoord, zCoord) & 1) == 1;
    }

    @Override
    protected void setLit(boolean lit) {
        int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord) & ~1;
        worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, lit ? meta | 1 : meta, 3);
    }

    @Override
    public int getFuelTemp(ItemStack stack) {
        return Recipes.isLog(stack) ? LOG_TEMP : 0;
    }

    @Override
    protected int getBurnTime(ItemStack stack) {
        return LOG_TIME;
    }

    @Override
    protected int getHeatedTemp() {
        return LOG_TEMP;
    }

    @Override
    protected int getHeatPerTick() {
        return 25;
    }

    /** Rain doesn't put it out, but eats the wood */
    @Override
    protected int getBurnSpeed() {
        boolean rain = worldObj.isRaining() && worldObj.canLightningStrikeAt(xCoord, yCoord + 1, zCoord);
        return rain ? 2 : super.getBurnSpeed();
    }

    /** Puts one log on, from the bottom up */
    public boolean addLog(ItemStack held) {
        if (getFuelTemp(held) <= 0) return false;
        for (int i = 0; i < FUEL; i++) {
            if (slots[i] != null) continue;
            slots[i] = held.splitStack(1);
            worldObj.playSoundEffect(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, "dig.wood", 0.8F, 0.9F);
            sync();
            return true;
        }
        return false;
    }

    /** Hangs the pot over the fire or lays the grill on it. What was cooking falls out. */
    public void setTop(int top) {
        for (int i = INPUT; i <= LAST; i++) {
            BlockTile.drop(worldObj, xCoord, yCoord, zCoord, slots[i]);
            slots[i] = null;
        }
        liquid = null;
        amount = 0;
        boiled = 0;
        changed = true;
        int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord) & 3;
        worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, meta | top << 2, 3);
        sync();
    }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (worldObj.isRemote) return;
        boolean moved = false;
        for (int i = 1; i < FUEL; i++) if (slots[i - 1] == null && slots[i] != null) {
            slots[i - 1] = slots[i];
            slots[i] = null;
            moved = true;
        }
        int now = 0;
        for (int i = 0; i < FUEL; i++) now = now * 6 + (slots[i] == null ? 5 : getStage(i));
        now = now * 2 + (boiled > 0 ? 1 : 0);
        if (now == look && !moved) return;
        look = now;
        sync();
    }

    /** How far a log has burned: 0 fresh, 1 dried, 2 red, 3 white, 4 cold. The numbers are TFC's. */
    public int getStage(int slot) {
        float hot = fuelTemp <= 0 ? 0 : Math.min(1F, temp / fuelTemp);
        if (hot < 0.1F || !isLit()) return slot < 2 && temp > 0 ? 4 : 0;
        float left = burnTotal <= 0 ? 0 : Math.min(1F, burnLeft / (float) burnTotal);
        return Math.round((3 - slot) * hot + slot * left);
    }

    @Override
    protected void work() {
        switch (getTop()) {
            case GRILL:
                for (int i = INPUT; i <= LAST; i++) roast(i);
                break;
            case POT:
                boil();
                break;
            default:
                heat();
        }
    }

    private void heat() {
        ItemStack input = slots[INPUT];
        if (input == null || !canHeat(input)) return;
        float hot = ItemHeat.heat(input, temp, 2F);
        if (input.getItem() instanceof ItemVessel) {
            ItemVessel.melt(input);
            return;
        }
        ItemStack cooked = Cooking.roast(input);
        if (cooked == null || hot < ROASTED) return;
        for (int i = OUTPUT; i <= OUTPUT + 1; i++) {
            if (slots[i] == null) slots[i] = cooked.copy();
            else if (slots[i].isItemEqual(cooked) && ItemStack.areItemStackTagsEqual(slots[i], cooked)
                && slots[i].stackSize + cooked.stackSize <= cooked.getMaxStackSize())
                slots[i].stackSize += cooked.stackSize;
            else continue;
            slots[INPUT] = null;
            return;
        }
    }

    private void roast(int slot) {
        ItemStack cooked = Cooking.roast(slots[slot]);
        if (cooked == null || ItemHeat.heat(slots[slot], temp, 2F) < ROASTED) return;
        slots[slot] = cooked.copy();
        sync();
    }

    private void boil() {
        if (changed) {
            changed = false;
            recipe = Cooking.findPot(contents(), liquid, amount);
        }
        if (recipe == null || temp < BOILING) {
            boiled = 0;
            return;
        }
        if (++boiled < COOK_TIME) return;
        boiled = 0;
        amount -= recipe.amount;
        if (amount <= 0) {
            amount = 0;
            liquid = null;
        }
        List<ItemStack> left = new ArrayList<>();
        left.add(recipe.output.copy());
        for (int i = INPUT; i <= LAST; i++) {
            if (slots[i] != null && slots[i].getItem()
                .hasContainerItem(slots[i]))
                left.add(
                    slots[i].getItem()
                        .getContainerItem(slots[i]));
            slots[i] = null;
        }
        for (int i = 0; i < left.size(); i++) if (i < 5) slots[INPUT + i] = left.get(i);
        else BlockTile.drop(worldObj, xCoord, yCoord, zCoord, left.get(i));
        changed = true;
        sync();
    }

    private List<ItemStack> contents() {
        List<ItemStack> items = new ArrayList<>();
        for (int i = INPUT; i <= LAST; i++) if (slots[i] != null) items.add(slots[i]);
        return items;
    }

    /** Water from a bucket or a jug, true when some went in */
    public boolean pour(EntityPlayer player, ItemStack held) {
        if (held.getItem() == Items.water_bucket) {
            if (amount > 0 && liquid != Liquid.WATER || amount == POT_MAX) return false;
            liquid = Liquid.WATER;
            amount = POT_MAX;
            if (!player.capabilities.isCreativeMode) {
                held.stackSize--;
                TileMachine.give(player, new ItemStack(Items.bucket));
            }
        } else {
            Liquid inside = held.getItem() instanceof ItemDrinkware ? ItemDrinkware.getLiquid(held) : null;
            if (inside == null || amount > 0 && liquid != inside) return false;
            int sips = ItemDrinkware.getSips(held);
            int moved = Math.min(sips, (POT_MAX - amount) / ItemDrinkware.SIP);
            if (moved == 0) return false;
            ItemDrinkware.set(held, inside, sips - moved);
            liquid = inside;
            amount += moved * ItemDrinkware.SIP;
        }
        worldObj.playSoundEffect(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, "game.neutral.swim", 0.3F, 1.4F);
        changed = true;
        sync();
        return true;
    }

    private static boolean canHeat(ItemStack stack) {
        return Cooking.roast(stack) != null || Recipes.isIngot(stack)
            || stack.getItem() instanceof ItemVessel
            || stack.getItem() instanceof ItemMold;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (slot < FUEL) return getFuelTemp(stack) > 0;
        int top = getTop();
        if (top == POT) return stack.getItem() != PItems.pot;
        if (top == GRILL) return Cooking.roast(stack) != null;
        return slot == INPUT && canHeat(stack);
    }

    @Override
    public int getSlotLimit(int slot) {
        return getTop() == OPEN && slot > INPUT ? 64 : 1;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        super.setInventorySlotContents(slot, stack);
        changed = true;
        look = -1;
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        changed = true;
        look = -1;
        return super.decrStackSize(slot, amount);
    }

    @Override
    public ItemStack[] getShown() {
        ItemStack[] shown = new ItemStack[5];
        if (getTop() != OPEN) System.arraycopy(slots, INPUT, shown, 0, 5);
        return shown;
    }

    @Override
    public float[] getPlace(int index) {
        if (getTop() == POT) return new float[] { 0.5F, 0.46F + 0.036F * (index + 1), 0.5F, index * 40, 1, 0.5F };
        float[][] places = { { 0.3F, 0.3F }, { 0.3F, 0.7F }, { 0.7F, 0.3F }, { 0.7F, 0.7F }, { 0.5F, 0.5F } };
        return new float[] { places[index][0], index == 4 ? 0.71F : 0.7F, places[index][1], 0, 1, 0.6F };
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        liquid = Liquid.of(nbt.getInteger("liquid") - 1);
        amount = nbt.getInteger("amount");
        boiled = nbt.getInteger("boiled");
        changed = true;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("liquid", liquid == null ? 0 : liquid.ordinal() + 1);
        nbt.setInteger("amount", amount);
        nbt.setInteger("boiled", boiled);
    }
}
