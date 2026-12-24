package com.ntnewhorizons.primordium.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.ItemMold;

public class TileMoldTable extends TileMachine implements IShowItems {

    public TileMoldTable() {
        super(1, 0);
    }

    @Override
    public int[][] getLayout() {
        return new int[0][];
    }

    @Override
    public boolean hasGui() {
        return false;
    }

    public boolean wants(Metal metal) {
        return slots[0] != null && ItemMold.accepts(slots[0], metal);
    }

    public int units() {
        return ItemMold.units(slots[0]);
    }

    public void fill(Metal metal, float temp) {
        slots[0] = ItemMold.fill(slots[0], metal, temp);
        sync();
    }

    @Override
    public boolean click(EntityPlayer player, ItemStack held, int side, float hx, float hy, float hz) {
        if (slots[0] != null) {
            give(player, slots[0]);
            slots[0] = null;
        } else if (held != null && held.getItem() instanceof ItemMold) {
            slots[0] = held.splitStack(1);
        }
        sync();
        return true;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return stack.getItem() instanceof ItemMold && ItemMold.getMetal(stack) == null;
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public ItemStack[] getShown() {
        return slots;
    }

    @Override
    public float[] getPlace(int index) {
        return new float[] { 0.5F, 0.52F, 0.5F, 0, 1, 1.4F };
    }
}
