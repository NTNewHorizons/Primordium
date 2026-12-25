package com.ntnewhorizons.primordium.tile;

import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.ntnewhorizons.primordium.item.ItemPan;

/** Gravel and sand in, ore out, as long as water runs next to it */
public class TileSluice extends TileMachine {

    private int progress;

    public TileSluice() {
        super(10, 1);
    }

    @Override
    public int[][] getLayout() {
        int[][] layout = new int[10][];
        layout[0] = new int[] { 35, 34 };
        for (int i = 0; i < 9; i++) layout[i + 1] = new int[] { 98 + i % 3 * 18, 16 + i / 3 * 18 };
        return layout;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot == 0 && (stack.getItem() == Item.getItemFromBlock(Blocks.gravel)
            || stack.getItem() == Item.getItemFromBlock(Blocks.sand));
    }

    @Override
    public boolean isOutput(int slot) {
        return slot > 0;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || slots[0] == null) return;
        if (worldObj.getTotalWorldTime() % 20 == 0 && !hasWater()) progress = Math.min(progress, 0);
        if (++progress < 100 || !hasWater()) return;
        progress = 0;
        use(0, 1);
        for (int wash = 0; wash < 3; wash++) {
            ItemStack found = ItemPan.find(worldObj.rand.nextInt(100));
            for (int i = 1; i < 10 && found != null; i++) if (addTo(i, found)) found = null;
        }
        markDirty();
    }

    private boolean hasWater() {
        for (int i = 0; i < 9; i++) if (worldObj.getBlock(xCoord + i % 3 - 1, yCoord, zCoord + i / 3 - 1)
            .getMaterial() == Material.water
            || worldObj.getBlock(xCoord + i % 3 - 1, yCoord + 1, zCoord + i / 3 - 1)
                .getMaterial() == Material.water)
            return true;
        return false;
    }

    @Override
    protected void updateFields() {
        fields[0] = progress;
    }

    @Override
    public void addLines(java.util.List<String> lines) {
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
