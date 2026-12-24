package com.ntnewhorizons.primordium.tile;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.block.BlockTile;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.item.ItemVessel;

/** Slots 0-4 fuel, 5-9 items to heat */
public class TileForge extends TileFire {

    public TileForge() {
        super(10, 5);
    }

    public void fillFuel(int charcoal) {
        for (int i = 0; i < charcoal; i++) {
            int slot = i % 5;
            if (slots[slot] == null) slots[slot] = new ItemStack(Items.coal, 1, 1);
            else slots[slot].stackSize++;
        }
    }

    @Override
    public int getFuelTemp(ItemStack stack) {
        if (stack == null || stack.getItem() != Items.coal) return 0;
        return stack.getItemDamage() == 1 ? 1350 : 1400;
    }

    @Override
    protected int getBurnTime(ItemStack stack) {
        return stack.getItemDamage() == 1 ? 1200 : 1600;
    }

    @Override
    protected int getHeatedTemp() {
        return 1350;
    }

    @Override
    protected int getHeatPerTick() {
        return 100;
    }

    @Override
    protected boolean canBurn() {
        return BlockTile.walledSides(worldObj, xCoord, yCoord, zCoord)
            && (BlockTile.solid(worldObj, xCoord, yCoord - 1, zCoord) || getSourceBelow() != null);
    }

    @Override
    protected void work() {
        BrickKiln.heat(this);
        for (int i = fuelSlots; i < slots.length; i++) {
            if (slots[i] == null) continue;
            ItemHeat.heat(slots[i], temp, 3F);
            if (slots[i].getItem() instanceof ItemVessel) ItemVessel.melt(slots[i]);
        }
    }
}
