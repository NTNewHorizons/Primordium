package com.ntnewhorizons.primordium.tile;

import net.minecraft.block.BlockFlower;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentTranslation;

import com.ntnewhorizons.primordium.item.PItems;

/** Bees move in by themselves when there are flowers around, and fill it with honey */
public class TileHive extends TileMachine {

    private static final int FULL = 24000;
    private int flowers;
    private int honey;

    public TileHive() {
        super(0, 0);
    }

    @Override
    public int[][] getLayout() {
        return new int[0][];
    }

    @Override
    public boolean hasGui() {
        return false;
    }

    public boolean hasBees() {
        return flowers >= 3;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || worldObj.getTotalWorldTime() % 200 != 0) return;
        flowers = 0;
        for (int dx = -5; dx <= 5; dx++) for (int dy = -2; dy <= 2; dy++) for (int dz = -5; dz <= 5; dz++) {
            if (worldObj.getBlock(xCoord + dx, yCoord + dy, zCoord + dz) instanceof BlockFlower) flowers++;
        }
        if (hasBees()) honey = Math.min(FULL, honey + 200 + Math.min(flowers, 20) * 10);
        markDirty();
    }

    @Override
    public boolean click(EntityPlayer player, ItemStack held, int side, float hx, float hy, float hz) {
        if (honey < FULL) {
            player.addChatMessage(
                hasBees() ? new ChatComponentTranslation("chat.primordium.hive.filling", honey * 100 / FULL)
                    : new ChatComponentTranslation("chat.primordium.hive.empty"));
            return true;
        }
        honey = 0;
        give(player, new ItemStack(PItems.material.get("honeycomb"), 2 + worldObj.rand.nextInt(2)));
        boolean smoke = false;
        for (int down = 1; down <= 3; down++)
            smoke |= worldObj.getTileEntity(xCoord, yCoord - down, zCoord) instanceof TileFire;
        if (!smoke) player.addPotionEffect(new PotionEffect(Potion.poison.id, 100, 0));
        markDirty();
        return true;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        flowers = nbt.getInteger("flowers");
        honey = nbt.getInteger("honey");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("flowers", flowers);
        nbt.setInteger("honey", honey);
    }
}
