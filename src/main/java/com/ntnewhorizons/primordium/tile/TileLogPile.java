package com.ntnewhorizons.primordium.tile;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.block.BlockLogPile;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.recipe.Recipes;

public class TileLogPile extends TileInv implements IStatus {

    private static final int MAX = 16;
    /** Seconds until a pile with air at it burns away */
    private static final int AIR = 20;

    private long done = -1;
    private int air;

    public TileLogPile() {
        super(4);
    }

    public int count() {
        int count = 0;
        for (ItemStack stack : slots) if (stack != null) count += stack.stackSize;
        return count;
    }

    @Override
    public void addStatus(java.util.List<net.minecraft.util.IChatComponent> lines) {
        lines.add(new net.minecraft.util.ChatComponentTranslation("status.primordium.logs", count(), MAX));
        if (done >= 0) lines.add(
            new net.minecraft.util.ChatComponentTranslation(
                "status.primordium.burning",
                Math.max(0, done - worldObj.getTotalWorldTime()) / 20));
        if (air > 0) lines.add(new net.minecraft.util.ChatComponentTranslation("status.primordium.air", AIR - air));
    }

    public boolean add(ItemStack held) {
        if (done >= 0 || !Recipes.isLog(held)) return false;
        int room = MAX - count();
        if (room <= 0) return false;
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null && !(slots[i].isItemEqual(held) && ItemStack.areItemStackTagsEqual(slots[i], held)))
                continue;
            int amount = Math.min(room, held.stackSize);
            if (slots[i] == null) slots[i] = held.splitStack(amount);
            else {
                slots[i].stackSize += amount;
                held.stackSize -= amount;
            }
            worldObj.playSoundEffect(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, "dig.wood", 1F, 0.8F);
            update();
            return true;
        }
        return false;
    }

    public ItemStack take() {
        if (done >= 0) return null;
        for (int i = slots.length - 1; i >= 0; i--) {
            if (slots[i] == null) continue;
            ItemStack out = slots[i].splitStack(1);
            if (slots[i].stackSize <= 0) slots[i] = null;
            if (count() == 0) worldObj.setBlockToAir(xCoord, yCoord, zCoord);
            else update();
            return out;
        }
        return null;
    }

    private void update() {
        int turned = worldObj.getBlockMetadata(xCoord, yCoord, zCoord) & BlockLogPile.TURNED;
        int meta = (count() - 1) / 4 + (done >= 0 ? BlockLogPile.BURNING : 0) + turned;
        worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, meta, 3);
        markDirty();
    }

    public boolean light() {
        if (done >= 0) return false;
        done = worldObj.getTotalWorldTime() + Config.charcoalTicks;
        update();
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || done < 0) return;
        if (worldObj.getTotalWorldTime() >= done) {
            int layers = Math.max(1, Math.min(8, Math.round(count() * (0.25F + worldObj.rand.nextFloat() * 0.25F))));
            java.util.Arrays.fill(slots, null);
            worldObj.setBlock(xCoord, yCoord, zCoord, PBlocks.charcoal, layers - 1, 3);
            return;
        }
        if ((worldObj.getTotalWorldTime() + xCoord + zCoord) % 20 != 0) return;
        boolean open = false;
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) open |= isOpen(dir);
        air = open ? air + 1 : 0;
        markDirty();
        if (air < AIR) return;
        java.util.Arrays.fill(slots, null);
        worldObj.setBlock(xCoord, yCoord, zCoord, Blocks.fire);
    }

    /** True where air gets in. The fire spreads to other piles. */
    private boolean isOpen(ForgeDirection dir) {
        int x = xCoord + dir.offsetX;
        int y = yCoord + dir.offsetY;
        int z = zCoord + dir.offsetZ;
        Block block = worldObj.getBlock(x, y, z);
        if (block == PBlocks.logPile) {
            PBlocks.logPile.ignite(worldObj, x, y, z);
            return false;
        }
        if (block == PBlocks.charcoal) return false;
        if (block.isSideSolid(worldObj, x, y, z, dir.getOpposite())
            && !block.isFlammable(worldObj, x, y, z, dir.getOpposite())) return false;
        if (block.isAir(worldObj, x, y, z)) worldObj.setBlock(x, y, z, Blocks.fire);
        return true;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        done = nbt.getLong("done");
        air = nbt.getInteger("air");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setLong("done", done);
        nbt.setInteger("air", air);
    }
}
