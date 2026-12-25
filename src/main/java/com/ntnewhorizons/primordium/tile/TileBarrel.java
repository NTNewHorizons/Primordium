package com.ntnewhorizons.primordium.tile;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;

import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.item.ItemDrinkware;
import com.ntnewhorizons.primordium.recipe.Brewing;

/** Slot 0 soaks, 1 takes buckets and jugs, 2 gives them back. Sealed it works through the long recipes. */
public class TileBarrel extends TileMachine {

    public static final int MAX = 10000;

    public Liquid liquid;
    public int amount;
    public boolean sealed;
    private long since;

    public TileBarrel() {
        super(3, 4);
    }

    @Override
    public int[][] getLayout() {
        return new int[][] { { 89, 37 }, { 35, 20 }, { 35, 54 } };
    }

    @Override
    public int getGuiHeight() {
        return 96;
    }

    @Override
    public int getButtons() {
        return 2;
    }

    @Override
    public void press(int button, EntityPlayer player) {
        if (button == 0) {
            sealed = !sealed;
            since = worldObj.getTotalWorldTime();
        } else if (!sealed) {
            amount = 0;
            liquid = null;
        }
        markDirty();
    }

    /** How much of it fits, and takes it when it does */
    public int fill(Liquid type, int mb) {
        if (type == null || sealed || liquid != null && amount > 0 && liquid != type) return 0;
        int added = Math.min(mb, MAX - amount);
        if (added > 0) {
            liquid = type;
            amount += added;
            markDirty();
        }
        return added;
    }

    public void drain(int mb) {
        amount = Math.max(0, amount - mb);
        if (amount == 0) liquid = null;
        markDirty();
    }

    @Override
    public boolean click(EntityPlayer player, ItemStack held, int side, float hx, float hy, float hz) {
        if (held == null || sealed) return false;
        if (liquid == Liquid.WATER && amount >= 100
            && ItemHeat.quench(held, worldObj, xCoord + 0.5, yCoord + 1, zCoord + 0.5)) {
            drain(100);
            return true;
        }
        ItemStack one = held.copy();
        one.stackSize = 1;
        ItemStack out = exchange(one, player.isSneaking());
        if (out == null) return false;
        if (held.getItem() instanceof ItemDrinkware) held.stackTagCompound = out.stackTagCompound;
        else if (!player.capabilities.isCreativeMode) {
            held.stackSize--;
            give(player, out);
        }
        return true;
    }

    /** What this one bucket or jug turns into, null when nothing moves */
    private ItemStack exchange(ItemStack held, boolean pour) {
        if (held.getItem() == Items.water_bucket)
            return MAX - amount >= 1000 && fill(Liquid.WATER, 1000) > 0 ? new ItemStack(Items.bucket) : null;
        if (held.getItem() == Items.bucket) {
            if (liquid != Liquid.WATER || amount < 1000) return null;
            drain(1000);
            return new ItemStack(Items.water_bucket);
        }
        if (!(held.getItem() instanceof ItemDrinkware)) return null;
        int sips = ItemDrinkware.getSips(held);
        int max = ((ItemDrinkware) held.getItem()).max;
        Liquid inside = ItemDrinkware.getLiquid(held);
        int moved;
        if (sips > 0 && (pour || amount == 0 || liquid != inside || sips == max)) {
            moved = fill(inside, sips * ItemDrinkware.SIP) / ItemDrinkware.SIP;
            ItemDrinkware.set(held, inside, sips - moved);
        } else {
            moved = Math.min(max - sips, amount / ItemDrinkware.SIP);
            if (moved > 0) {
                ItemDrinkware.set(held, liquid, sips + moved);
                drain(moved * ItemDrinkware.SIP);
            }
        }
        return moved > 0 ? held : null;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || worldObj.getTotalWorldTime() % 20 != 0) return;
        if (!sealed) {
            if (slots[1] != null && slots[2] == null) {
                ItemStack out = exchange(slots[1].copy(), false);
                if (out != null) {
                    slots[1] = null;
                    slots[2] = out;
                    markDirty();
                }
            }
            if (worldObj.isRaining() && worldObj.canLightningStrikeAt(xCoord, yCoord + 1, zCoord))
                fill(Liquid.WATER, 20);
            Brewing.Recipe recipe = Brewing.find(slots[0], liquid);
            if (recipe != null && recipe.isQuick()) finish(recipe);
            return;
        }
        Brewing.Recipe recipe = Brewing.find(slots[0], liquid);
        if (recipe != null && worldObj.getTotalWorldTime() - since >= recipe.time) finish(recipe);
    }

    private void finish(Brewing.Recipe recipe) {
        if (recipe.to != null) {
            int needed = (amount + recipe.amount - 1) / recipe.amount;
            if (slots[0].stackSize < needed) return;
            use(0, needed);
            liquid = recipe.to;
        } else {
            int fits = recipe.output.getMaxStackSize() / recipe.output.stackSize;
            int soaked = Math.min(Math.min(slots[0].stackSize, fits), amount / recipe.amount);
            if (soaked == 0) return;
            drain(soaked * recipe.amount);
            ItemStack left = slots[0].stackSize > soaked ? slots[0].splitStack(slots[0].stackSize - soaked) : null;
            slots[0] = recipe.output.copy();
            slots[0].stackSize *= soaked;
            com.ntnewhorizons.primordium.block.BlockTile.drop(worldObj, xCoord, yCoord + 1, zCoord, left);
        }
        since = worldObj.getTotalWorldTime();
        markDirty();
    }

    @Override
    public boolean isOutput(int slot) {
        return slot == 2;
    }

    @Override
    public int getSlotLimit(int slot) {
        return slot == 0 ? 64 : 1;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (sealed) return false;
        return slot == 0 || slot == 1 && (stack.getItem() == Items.water_bucket || stack.getItem() == Items.bucket
            || stack.getItem() instanceof ItemDrinkware);
    }

    @Override
    protected void updateFields() {
        fields[0] = liquid == null ? -1 : liquid.ordinal();
        fields[1] = amount;
        fields[2] = sealed ? 1 : 0;
        Brewing.Recipe recipe = sealed ? Brewing.find(slots[0], liquid) : null;
        fields[3] = recipe == null ? -1
            : (int) Math.min(100, (worldObj.getTotalWorldTime() - since) * 100 / recipe.time);
    }

    @Override
    public void addLines(List<String> lines) {
        Liquid type = Liquid.of(fields[0]);
        lines.add(
            type == null ? StatCollector.translateToLocal("tip.primordium.empty")
                : type.getName() + " " + fields[1] + " mB");
        lines.add(StatCollector.translateToLocal(fields[2] == 1 ? "gui.primordium.sealed" : "gui.primordium.open"));
        if (fields[3] >= 0) lines.add(fields[3] + "%");
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        liquid = Liquid.of(nbt.getInteger("liquid") - 1);
        amount = nbt.getInteger("amount");
        sealed = nbt.getBoolean("sealed");
        since = nbt.getLong("since");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("liquid", liquid == null ? 0 : liquid.ordinal() + 1);
        nbt.setInteger("amount", amount);
        nbt.setBoolean("sealed", sealed);
        nbt.setLong("since", since);
    }
}
