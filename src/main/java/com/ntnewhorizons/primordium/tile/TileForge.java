package com.ntnewhorizons.primordium.tile;

import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

import com.ntnewhorizons.primordium.block.BlockTile;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.heat.Meltable;
import com.ntnewhorizons.primordium.item.ItemMold;
import com.ntnewhorizons.primordium.item.ItemVessel;

/** Slots 0-4 fuel, 5-9 items to heat, 10-13 molds that catch what melts */
public class TileForge extends TileFire {

    public static final int MOLDS = 10;

    public TileForge() {
        super(14, 5);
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

    /** Dirt and wood would not take the heat */
    @Override
    public boolean canBurn() {
        return BlockTile.rockSides(worldObj, xCoord, yCoord, zCoord)
            && (BlockTile.rock(worldObj, xCoord, yCoord - 1, zCoord) || getSourceBelow() != null);
    }

    @Override
    public void addStatus(List<IChatComponent> lines) {
        super.addStatus(lines);
        if (!canBurn()) lines.add(new ChatComponentTranslation("chat.primordium.forge.pit"));
    }

    @Override
    protected void work() {
        for (int i = fuelSlots; i < MOLDS; i++) {
            if (slots[i] == null) continue;
            float heat = ItemHeat.heat(slots[i], temp, 3F);
            if (slots[i].getItem() instanceof ItemVessel) ItemVessel.melt(slots[i]);
            Meltable melt = Meltable.of(slots[i]);
            if (melt != null && heat >= melt.metal.melting) cast(i, melt, heat);
        }
    }

    private void cast(int slot, Meltable melt, float heat) {
        for (int i = MOLDS; i < slots.length; i++) {
            if (slots[i] == null || slots[i].stackSize > 1 || !ItemMold.accepts(slots[i], melt.metal)) continue;
            int units = ItemMold.units(slots[i]);
            int needed = (units + melt.units - 1) / melt.units;
            if (slots[slot].stackSize < needed || needed * melt.units != units) continue;
            slots[i] = ItemMold.fill(slots[i], melt.metal, heat);
            slots[slot].stackSize -= needed;
            if (slots[slot].stackSize <= 0) slots[slot] = null;
            return;
        }
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot >= MOLDS ? stack.getItem() instanceof ItemMold : super.isItemValidForSlot(slot, stack);
    }

    @Override
    public int getSlotLimit(int slot) {
        return slot >= MOLDS ? 1 : 64;
    }
}
