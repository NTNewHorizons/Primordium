package com.ntnewhorizons.primordium.tile;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;

import com.ntnewhorizons.primordium.food.FoodRot;
import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.item.ItemDrinkware;
import com.ntnewhorizons.primordium.recipe.Brewing;

/** Slot 0 goes in, slot 1 comes out. Sealed it brews and keeps food fresh. */
public class TileBarrel extends TileMachine {

    public static final int MAX = 10000;

    public Liquid liquid;
    public int amount;
    public boolean sealed;
    private long since;
    private long lastDay;

    public TileBarrel() {
        super(2, 4);
    }

    @Override
    public int[][] getLayout() {
        return new int[][] { { 26, 24 }, { 26, 50 } };
    }

    @Override
    public String[] getButtons() {
        return new String[] { "seal", "empty" };
    }

    @Override
    public void press(int button, EntityPlayer player) {
        if (button == 0) {
            sealed = !sealed;
            since = worldObj.getTotalWorldTime();
            lastDay = since / 24000;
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
        if (held.getItem() == Items.water_bucket || held.getItem() == Items.milk_bucket) {
            if (MAX - amount < 1000
                || fill(held.getItem() == Items.water_bucket ? Liquid.WATER : Liquid.MILK, 1000) == 0) return true;
            if (!player.capabilities.isCreativeMode) {
                held.stackSize--;
                give(player, new ItemStack(Items.bucket));
            }
            return true;
        }
        if (held.getItem() == Items.bucket && amount >= 1000 && (liquid == Liquid.WATER || liquid == Liquid.MILK)) {
            ItemStack full = new ItemStack(liquid == Liquid.WATER ? Items.water_bucket : Items.milk_bucket);
            held.stackSize--;
            drain(1000);
            give(player, full);
            return true;
        }
        if (!(held.getItem() instanceof ItemDrinkware)) return false;
        int sips = ItemDrinkware.getSips(held);
        int max = ((ItemDrinkware) held.getItem()).max;
        if (sips > 0
            && (player.isSneaking() || amount == 0 || liquid != ItemDrinkware.getLiquid(held) || sips == max)) {
            int moved = fill(ItemDrinkware.getLiquid(held), sips * ItemDrinkware.SIP) / ItemDrinkware.SIP;
            ItemDrinkware.set(held, ItemDrinkware.getLiquid(held), sips - moved);
        } else {
            int moved = Math.min(max - sips, amount / ItemDrinkware.SIP);
            if (moved > 0) {
                ItemDrinkware.set(held, liquid, sips + moved);
                drain(moved * ItemDrinkware.SIP);
            }
        }
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || worldObj.getTotalWorldTime() % 20 != 0) return;
        if (!sealed) {
            if (worldObj.isRaining() && worldObj.canLightningStrikeAt(xCoord, yCoord + 1, zCoord))
                fill(Liquid.WATER, 20);
            Brewing.Recipe recipe = Brewing.find(slots[0], liquid);
            if (recipe != null && recipe.time <= 200) finish(recipe);
            return;
        }
        long day = worldObj.getTotalWorldTime() / 24000;
        if (day > lastDay) {
            FoodRot.pause(this, (int) (day - lastDay));
            lastDay = day;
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
            while (slots[0] != null && amount >= recipe.amount && fits(1, recipe.output)) {
                addTo(1, recipe.output);
                use(0, 1);
                drain(recipe.amount);
            }
        }
        since = worldObj.getTotalWorldTime();
        markDirty();
    }

    @Override
    public boolean isOutput(int slot) {
        return slot == 1;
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
        lastDay = nbt.getLong("lastDay");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("liquid", liquid == null ? 0 : liquid.ordinal() + 1);
        nbt.setInteger("amount", amount);
        nbt.setBoolean("sealed", sealed);
        nbt.setLong("since", since);
        nbt.setLong("lastDay", lastDay);
    }
}
