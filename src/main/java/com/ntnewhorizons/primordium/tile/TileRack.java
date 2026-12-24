package com.ntnewhorizons.primordium.tile;

import java.util.function.Supplier;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.ntnewhorizons.primordium.food.FoodRot;
import com.ntnewhorizons.primordium.heat.ItemHeat;

/** Four things you can see: drying rack, grill, tool rack, shelf */
public class TileRack extends TileMachine implements IShowItems {

    public enum Kind {
        DRYING,
        GRILL,
        TOOLS,
        SHELF
    }

    private Kind kind;
    private final int[] progress = new int[4];

    public TileRack() {
        super(4, 0);
    }

    public static Supplier<net.minecraft.tileentity.TileEntity> of(Kind kind) {
        return () -> {
            TileRack rack = new TileRack();
            rack.kind = kind;
            return rack;
        };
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
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (kind == Kind.DRYING) return stack.getItem() instanceof ItemFood;
        if (kind == Kind.GRILL) return TileFirepit.getCooked(stack) != null;
        return kind != Kind.TOOLS || stack.getMaxStackSize() == 1;
    }

    @Override
    public int getInventoryStackLimit() {
        return kind == Kind.SHELF ? 64 : 1;
    }

    @Override
    public boolean click(EntityPlayer player, ItemStack held, int side, float hx, float hy, float hz) {
        float across = side == 4 || side == 5 ? hz : hx;
        int near = kind == Kind.TOOLS || kind == Kind.SHELF ? (across > 0.5F ? 1 : 0) + (hy < 0.5F ? 2 : 0)
            : (hx > 0.5F ? 1 : 0) + (hz > 0.5F ? 2 : 0);
        if (slots[near] != null) {
            give(player, slots[near]);
            slots[near] = null;
        } else if (held != null && isItemValidForSlot(near, held)) {
            slots[near] = held.splitStack(Math.min(held.stackSize, getInventoryStackLimit()));
        }
        progress[near] = 0;
        sync();
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || worldObj.getTotalWorldTime() % 20 != 0) return;
        if (kind == Kind.GRILL) {
            if (!TileStill.isHot(worldObj.getTileEntity(xCoord, yCoord - 1, zCoord))) return;
            for (int i = 0; i < 4; i++) {
                ItemStack cooked = TileFirepit.getCooked(slots[i]);
                if (cooked == null || (progress[i] += 20) < 200) continue;
                slots[i] = cooked.copy();
                ItemHeat.set(slots[i], 200);
                progress[i] = 0;
                sync();
            }
        } else if (kind == Kind.DRYING) {
            boolean smoke = false;
            for (int down = 1; down <= 3; down++) {
                net.minecraft.tileentity.TileEntity below = worldObj.getTileEntity(xCoord, yCoord - down, zCoord);
                smoke |= below instanceof TileFire && ((TileFire) below).isLit();
            }
            if (!smoke && worldObj.isRaining() && worldObj.canLightningStrikeAt(xCoord, yCoord + 1, zCoord)) return;
            FoodRot.Kept way = smoke ? FoodRot.Kept.SMOKED : FoodRot.Kept.DRIED;
            for (int i = 0; i < 4; i++) {
                if (slots[i] == null || FoodRot.has(slots[i], way) || (progress[i] += 20) < 8000) continue;
                FoodRot.keep(slots[i], way);
                progress[i] = 0;
                sync();
            }
        }
    }

    @Override
    public ItemStack[] getShown() {
        return slots;
    }

    @Override
    public float[] getPlace(int index) {
        float across = 0.28F + (index & 1) * 0.44F;
        if (kind == Kind.DRYING || kind == Kind.GRILL)
            return new float[] { across, kind == Kind.GRILL ? 0.14F : 0.9F, 0.28F + (index >> 1) * 0.44F, 0, 1, 0.9F };
        float height = index < 2 ? 0.55F : 0.08F;
        int facing = getBlockMetadata();
        if (facing == 2) return new float[] { across, height, 0.85F, 180, 0, 0.9F };
        if (facing == 3) return new float[] { across, height, 0.15F, 0, 0, 0.9F };
        if (facing == 4) return new float[] { 0.85F, height, across, 90, 0, 0.9F };
        return new float[] { 0.15F, height, across, 270, 0, 0.9F };
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        kind = Kind.values()[nbt.getInteger("kind") % 4];
        int[] saved = nbt.getIntArray("progress");
        System.arraycopy(saved, 0, progress, 0, Math.min(4, saved.length));
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("kind", kind == null ? 0 : kind.ordinal());
        nbt.setIntArray("progress", progress);
    }
}
