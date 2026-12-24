package com.ntnewhorizons.primordium.tile;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;

import com.ntnewhorizons.primordium.food.FoodRot;
import com.ntnewhorizons.primordium.item.Sizes;

/** A box with slots. Pottery can be sealed, then nothing in it rots. */
public class TileStorage extends TileMachine {

    private Sizes max = Sizes.HUGE;
    private boolean canSeal;
    private boolean sealed;
    private long lastDay;

    public TileStorage() {
        this(27);
    }

    private TileStorage(int size) {
        super(size, 1);
    }

    public static Supplier<TileEntity> of(int size, Sizes max, boolean canSeal) {
        return () -> {
            TileStorage tile = new TileStorage(size);
            tile.max = max;
            tile.canSeal = canSeal;
            return tile;
        };
    }

    private int columns() {
        return slots.length % 9 == 0 && slots.length > 9 ? 9 : slots.length == 9 ? 3 : 5;
    }

    @Override
    public int[][] getLayout() {
        int columns = columns();
        int[][] layout = new int[slots.length][];
        for (int i = 0; i < layout.length; i++)
            layout[i] = new int[] { 89 - columns * 9 + i % columns * 18, 18 + i / columns * 18 };
        return layout;
    }

    @Override
    public String[] getButtons() {
        return canSeal ? new String[] { "seal" } : new String[0];
    }

    @Override
    public void press(int button, EntityPlayer player) {
        sealed = !sealed;
        lastDay = worldObj.getTotalWorldTime() / 24000;
        markDirty();
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return !sealed && Sizes.of(stack)
            .ordinal() <= max.ordinal();
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || worldObj.getTotalWorldTime() % 200 != 0) return;
        long day = worldObj.getTotalWorldTime() / 24000;
        if (sealed && day > lastDay) FoodRot.pause(this, (int) (day - lastDay));
        else if (!sealed) FoodRot.update(this);
        lastDay = day;
    }

    @Override
    protected void updateFields() {
        fields[0] = sealed ? 1 : 0;
    }

    @Override
    public void addLines(List<String> lines) {
        if (fields[0] == 1) lines.add(StatCollector.translateToLocal("gui.primordium.sealed"));
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        max = Sizes.values()[nbt.getInteger("max") % Sizes.values().length];
        canSeal = nbt.getBoolean("canSeal");
        sealed = nbt.getBoolean("sealed");
        lastDay = nbt.getLong("lastDay");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("max", max.ordinal());
        nbt.setBoolean("canSeal", canSeal);
        nbt.setBoolean("sealed", sealed);
        nbt.setLong("lastDay", lastDay);
    }
}
