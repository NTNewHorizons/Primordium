package com.ntnewhorizons.primordium.tile;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.oredict.OreDictionary;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.block.BlockTile;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.item.PItems;

/** Ore and charcoal go in from the top of the chimney, up to 8 of each per level */
public class TileBloomery extends TileEntity implements IStatus {

    private static final int PER_LEVEL = 8;

    private int units;
    private int charcoal;
    private long done = -1;

    private ForgeDirection back() {
        return ForgeDirection.getOrientation(worldObj.getBlockMetadata(xCoord, yCoord, zCoord) % 8)
            .getOpposite();
    }

    /** Levels of the chimney, 0 when it isn't closed */
    public int getLevels() {
        ForgeDirection back = back();
        int x = xCoord + back.offsetX;
        int z = zCoord + back.offsetZ;
        if (!BlockTile.solid(worldObj, x, yCoord - 1, z)) return 0;
        int levels = 0;
        while (levels < 3 && isShaft(x, yCoord + levels, z, levels == 0)) levels++;
        return levels;
    }

    private boolean isShaft(int x, int y, int z, boolean door) {
        Block inside = worldObj.getBlock(x, y, z);
        if (!inside.isAir(worldObj, x, y, z) && inside.getMaterial() != net.minecraft.block.material.Material.fire)
            return false;
        for (int side = 2; side < 6; side++) {
            ForgeDirection dir = ForgeDirection.getOrientation(side);
            int wx = x + dir.offsetX;
            int wz = z + dir.offsetZ;
            if (door && wx == xCoord && wz == zCoord) continue;
            if (!BlockTile.solid(worldObj, wx, y, wz) || worldObj.getBlock(wx, y, wz)
                .getMaterial() != net.minecraft.block.material.Material.rock) return false;
        }
        return true;
    }

    public boolean light() {
        if (done >= 0 || units < 100 || charcoal * 100 < units || getLevels() == 0) return false;
        done = worldObj.getTotalWorldTime() + Config.bloomeryTicks;
        worldObj.setBlockMetadataWithNotify(
            xCoord,
            yCoord,
            zCoord,
            worldObj.getBlockMetadata(xCoord, yCoord, zCoord) | 8,
            3);
        markDirty();
        return true;
    }

    @Override
    public void addStatus(List<IChatComponent> lines) {
        lines.add(getStatus());
    }

    public IChatComponent getStatus() {
        if (getLevels() == 0) return new ChatComponentTranslation("chat.primordium.bloomery.chimney");
        if (done >= 0) return new ChatComponentTranslation(
            "chat.primordium.bloomery.burning",
            (done - worldObj.getTotalWorldTime()) / 20);
        int max = getLevels() * PER_LEVEL;
        return new ChatComponentTranslation("chat.primordium.bloomery.content", units / 100F, max, charcoal, max);
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        ForgeDirection back = back();
        if (done >= 0) {
            if (worldObj.getTotalWorldTime() % 10 == 0) smoke(back);
            if (worldObj.getTotalWorldTime() < done) return;
            ForgeDirection front = back.getOpposite();
            ItemStack blooms = new ItemStack(PItems.bloom, units / 100);
            ItemHeat.set(blooms, 1300);
            BlockTile.drop(worldObj, xCoord + front.offsetX, yCoord, zCoord + front.offsetZ, blooms);
            units = 0;
            charcoal = 0;
            done = -1;
            worldObj.setBlockMetadataWithNotify(
                xCoord,
                yCoord,
                zCoord,
                worldObj.getBlockMetadata(xCoord, yCoord, zCoord) & 7,
                3);
            markDirty();
            return;
        }
        if (worldObj.getTotalWorldTime() % 10 == 0) collect(back);
    }

    private void smoke(ForgeDirection back) {
        int top = Math.max(1, getLevels());
        ((net.minecraft.world.WorldServer) worldObj).func_147487_a(
            "largesmoke",
            xCoord + back.offsetX + 0.5,
            yCoord + top,
            zCoord + back.offsetZ + 0.5,
            3,
            0.1,
            0.2,
            0.1,
            0.02);
    }

    private void collect(ForgeDirection back) {
        int levels = getLevels();
        if (levels == 0) return;
        int x = xCoord + back.offsetX;
        int z = zCoord + back.offsetZ;
        int max = levels * PER_LEVEL;
        List<EntityItem> items = worldObj.getEntitiesWithinAABB(
            EntityItem.class,
            AxisAlignedBB.getBoundingBox(x, yCoord, z, x + 1, yCoord + levels, z + 1));
        for (EntityItem entity : items) {
            ItemStack stack = entity.getEntityItem();
            int iron = ironUnits(stack);
            int used = 0;
            if (iron > 0) {
                used = Math.min(stack.stackSize, (max * 100 - units) / iron);
                units += used * iron;
            } else if (stack.getItem() == Items.coal && stack.getItemDamage() == 1) {
                used = Math.min(stack.stackSize, max - charcoal);
                charcoal += used;
            }
            if (used <= 0) continue;
            stack.stackSize -= used;
            if (stack.stackSize <= 0) entity.setDead();
            else entity.setEntityItemStack(stack);
            worldObj.playSoundEffect(x + 0.5, yCoord + 0.5, z + 0.5, "dig.gravel", 0.6F, 0.8F);
            markDirty();
        }
    }

    public static int ironUnits(ItemStack stack) {
        for (int id : OreDictionary.getOreIDs(stack)) {
            String name = OreDictionary.getOreName(id);
            if (name.equals("oreIron") || name.equals("dustIron")) return 100;
            if (name.equals("oreSmallIron")) return 25;
        }
        return 0;
    }

    @Override
    public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta,
        net.minecraft.world.World world, int x, int y, int z) {
        return oldBlock != newBlock;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        units = nbt.getInteger("units");
        charcoal = nbt.getInteger("charcoal");
        done = nbt.getLong("done");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("units", units);
        nbt.setInteger("charcoal", charcoal);
        nbt.setLong("done", done);
    }
}
