package com.ntnewhorizons.primordium.tile;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import com.ntnewhorizons.primordium.food.Liquid;

import api.hbm.tile.IHeatSource;

/** Stands on a fire between two barrels, takes from one and drips into the other */
public class TileStill extends TileMachine {

    private static final int STEP = 100;
    private int progress;
    private int state;

    public TileStill() {
        super(0, 2);
    }

    @Override
    public int[][] getLayout() {
        return new int[0][];
    }

    /** Fires, forges and NTM heaters all count */
    public static boolean isHot(TileEntity below) {
        if (below instanceof TileFire) return ((TileFire) below).temp > 300;
        if (!(below instanceof IHeatSource) || ((IHeatSource) below).getHeatStored() < 1000) return false;
        ((IHeatSource) below).useUpHeat(20);
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        state = isHot(worldObj.getTileEntity(xCoord, yCoord - 1, zCoord)) ? 1 : 0;
        if (state == 0) return;
        if (++progress < 40) return;
        progress = 0;
        for (int side = 2; side < 6; side++) {
            TileBarrel from = barrel(side);
            if (from == null || from.sealed || from.amount < STEP * 2) continue;
            Liquid out = Liquid.distilled(from.liquid);
            if (out == null) continue;
            for (int other = 2; other < 6; other++) {
                TileBarrel to = barrel(other);
                if (other == side || to == null || to.sealed || to.fill(out, STEP) == 0) continue;
                from.drain(out == Liquid.WATER ? STEP : STEP * 2);
                state = 2;
                return;
            }
        }
    }

    private TileBarrel barrel(int side) {
        ForgeDirection dir = ForgeDirection.getOrientation(side);
        TileEntity tile = worldObj.getTileEntity(xCoord + dir.offsetX, yCoord, zCoord + dir.offsetZ);
        return tile instanceof TileBarrel ? (TileBarrel) tile : null;
    }

    @Override
    protected void updateFields() {
        fields[0] = state;
    }

    @Override
    public void addLines(List<String> lines) {
        lines.add(StatCollector.translateToLocal(fields[0] == 0 ? "gui.primordium.no_heat" : "gui.primordium.still"));
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        progress = nbt.getInteger("progress");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("progress", progress);
    }
}
