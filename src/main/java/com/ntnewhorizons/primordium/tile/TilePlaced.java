package com.ntnewhorizons.primordium.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** Up to four things lying on the ground */
public class TilePlaced extends TileMachine implements IShowItems {

    /** Ticks in a brick kiln */
    int baked;

    public TilePlaced() {
        super(4, 0);
    }

    @Override
    public int[][] getLayout() {
        return new int[0][];
    }

    @Override
    public boolean hasGui() {
        return false;
    }

    @Override
    public void readFromNBT(net.minecraft.nbt.NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        baked = nbt.getInteger("baked");
    }

    @Override
    public void writeToNBT(net.minecraft.nbt.NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("baked", baked);
    }

    public boolean put(ItemStack held) {
        for (int i = 0; i < slots.length; i++) if (slots[i] == null) {
            slots[i] = held.splitStack(held.stackSize);
            baked = 0;
            sync();
            return true;
        }
        return false;
    }

    @Override
    public boolean click(EntityPlayer player, ItemStack held, int side, float hx, float hy, float hz) {
        int near = (hx > 0.5F ? 1 : 0) + (hz > 0.5F ? 2 : 0);
        for (int i = 0; i < 4; i++) {
            int slot = (near + i) % 4;
            if (slots[slot] == null) continue;
            give(player, slots[slot]);
            slots[slot] = null;
            break;
        }
        boolean empty = true;
        for (ItemStack stack : slots) empty &= stack == null;
        if (empty) worldObj.setBlockToAir(xCoord, yCoord, zCoord);
        else sync();
        return true;
    }

    @Override
    public ItemStack[] getShown() {
        return slots;
    }

    @Override
    public float[] getPlace(int index) {
        return new float[] { 0.25F + (index & 1) * 0.5F, 0.03F, 0.25F + (index >> 1) * 0.5F, 0, 1, 1F };
    }
}
