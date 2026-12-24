package com.ntnewhorizons.primordium.tile;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.ntnewhorizons.primordium.item.PItems;

/** Sixteen greens become one compost in a day */
public class TileComposter extends TileMachine {

    private int progress;

    public TileComposter() {
        super(2, 1);
    }

    @Override
    public int[][] getLayout() {
        return new int[][] { { 53, 35 }, { 107, 35 } };
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        Item item = stack.getItem();
        Block block = Block.getBlockFromItem(item);
        return slot == 0 && (item instanceof ItemFood || item instanceof ItemSeeds
            || item == PItems.straw
            || item == PItems.seeds
            || item == PItems.cutting
            || block instanceof net.minecraftforge.common.IPlantable
            || block instanceof net.minecraft.block.BlockLeavesBase);
    }

    @Override
    public boolean isOutput(int slot) {
        return slot == 1;
    }

    @Override
    public void updateEntity() {
        ItemStack out = new ItemStack(PItems.material.get("compost"));
        if (worldObj.isRemote || slots[0] == null || slots[0].stackSize < 16 || !fits(1, out)) return;
        if (++progress < 24000) return;
        progress = 0;
        use(0, 16);
        addTo(1, out);
        markDirty();
    }

    @Override
    protected void updateFields() {
        fields[0] = progress / 240;
    }

    @Override
    public void addLines(List<String> lines) {
        lines.add(fields[0] + "%");
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        progress = nbt.getInteger("progress");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("progress", progress);
    }
}
