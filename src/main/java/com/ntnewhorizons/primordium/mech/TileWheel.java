package com.ntnewhorizons.primordium.mech;

import java.util.function.Supplier;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;

import com.ntnewhorizons.primordium.tile.TileMachine;

/** Water wheel or windmill */
public class TileWheel extends TileMachine implements Power.ISource {

    public boolean wind;
    private int power;

    public TileWheel() {
        super(0, 0);
    }

    public static Supplier<TileEntity> of(boolean wind) {
        return () -> {
            TileWheel wheel = new TileWheel();
            wheel.wind = wind;
            return wheel;
        };
    }

    @Override
    public int getPower() {
        return power;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || worldObj.getTotalWorldTime() % 40 != 0) return;
        int now = wind ? measureWind() : measureWater();
        if (now == power) return;
        power = now;
        sync();
    }

    /** Running water on the sides and below pushes, still water and water on top brake */
    private int measureWater() {
        int push = 0;
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
            if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) != 1
                || worldObj.getBlock(xCoord + dx, yCoord + dy, zCoord + dz)
                    .getMaterial() != Material.water)
                continue;
            if (worldObj.getBlockMetadata(xCoord + dx, yCoord + dy, zCoord + dz) > 0) push += 4;
        }
        return Math.min(8, push);
    }

    private int measureWind() {
        if (!worldObj.canBlockSeeTheSky(xCoord, yCoord + 1, zCoord)) return 0;
        int open = 0;
        for (int dx = -2; dx <= 2; dx++) for (int dy = -2; dy <= 2; dy++)
            for (int dz = -2; dz <= 2; dz++) if (worldObj.isAirBlock(xCoord + dx, yCoord + dy, zCoord + dz)) open++;
        return open < 80 ? 0 : Wind.get(worldObj) * (yCoord > 80 ? 3 : 2) / 2;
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
    public boolean click(EntityPlayer player, ItemStack held, int side, float hx, float hy, float hz) {
        player.addChatMessage(new ChatComponentTranslation("chat.primordium.power", power));
        return true;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        wind = nbt.getBoolean("wind");
        power = nbt.getInteger("power");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setBoolean("wind", wind);
        nbt.setInteger("power", power);
    }

    @Override
    public net.minecraft.util.AxisAlignedBB getRenderBoundingBox() {
        return net.minecraft.util.AxisAlignedBB
            .getBoundingBox(xCoord - 2, yCoord - 2, zCoord - 2, xCoord + 3, yCoord + 3, zCoord + 3);
    }
}
