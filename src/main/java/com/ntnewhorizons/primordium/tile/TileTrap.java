package com.ntnewhorizons.primordium.tile;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.block.material.Material;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

import com.ntnewhorizons.primordium.animal.Animals;
import com.ntnewhorizons.primordium.item.PItems;

/** Lobster trap and nest box, both fill up while nobody looks. Slot 0 of the trap is bait. */
public class TileTrap extends TileMachine {

    private boolean nest;
    private int progress;

    public TileTrap() {
        super(5, 0);
    }

    public static Supplier<TileEntity> of(boolean nest) {
        return () -> {
            TileTrap trap = new TileTrap();
            trap.nest = nest;
            return trap;
        };
    }

    @Override
    public int[][] getLayout() {
        return new int[][] { { 35, 35 }, { 80, 26 }, { 98, 26 }, { 80, 44 }, { 98, 44 } };
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot == 0 && !nest && stack.getItem() instanceof ItemFood;
    }

    @Override
    public boolean isOutput(int slot) {
        return slot > 0;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || worldObj.getTotalWorldTime() % 100 != 0) return;
        if (nest) {
            List<EntityChicken> hens = worldObj.getEntitiesWithinAABB(
                EntityChicken.class,
                AxisAlignedBB.getBoundingBox(xCoord - 4, yCoord - 2, zCoord - 4, xCoord + 5, yCoord + 3, zCoord + 5));
            int laying = 0;
            for (EntityChicken hen : hens) if (!hen.isChild() && !Animals.isMale(hen)) laying++;
            progress += Math.min(6, laying) * 100;
            if (progress < 12000) return;
            catchItem(new ItemStack(Items.egg));
        } else {
            int water = 0;
            for (int dx = -1; dx <= 1; dx++) for (int dy = 0; dy <= 1; dy++)
                for (int dz = -1; dz <= 1; dz++) if (worldObj.getBlock(xCoord + dx, yCoord + dy, zCoord + dz)
                    .getMaterial() == Material.water) water++;
            if (water < 6) return;
            progress += slots[0] == null ? 100 : 400;
            if (progress < 24000) return;
            if (slots[0] != null) use(0, 1);
            int roll = worldObj.rand.nextInt(10);
            catchItem(
                roll < 4 ? PItems.food.stack("shellfish", 1 + worldObj.rand.nextInt(3))
                    : roll < 7 ? PItems.food.stack("lobster", 1)
                        : new ItemStack(Items.fish, 1, worldObj.rand.nextInt(2)));
        }
        progress = 0;
    }

    private void catchItem(ItemStack stack) {
        for (int i = 1; i < 5; i++) if (addTo(i, stack)) break;
        markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        nest = nbt.getBoolean("nest");
        progress = nbt.getInteger("progress");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setBoolean("nest", nest);
        nbt.setInteger("progress", progress);
    }
}
