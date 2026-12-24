package com.ntnewhorizons.primordium.building;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

/** 8 x 8 x 8 cubes of another block, one bit each */
public class TileCarved extends TileEntity {

    private static final int SIZE = 8;

    public Block block = Blocks.stone;
    public int meta;
    /** One layer each, from the bottom up */
    private final long[] cubes = new long[SIZE];
    private List<float[]> boxes;

    public TileCarved() {
        Arrays.fill(cubes, -1L);
    }

    private static long bit(int x, int z) {
        return 1L << z * SIZE + x;
    }

    public boolean has(int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < SIZE && y < SIZE && z < SIZE && (cubes[y] & bit(x, z)) != 0;
    }

    public void remove(int x, int y, int z) {
        cubes[y] &= ~bit(x, z);
        boxes = null;
        markDirty();
        for (long layer : cubes) if (layer != 0) {
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
            return;
        }
        worldObj.setBlockToAir(xCoord, yCoord, zCoord);
    }

    /** The cubes joined into bigger boxes */
    public List<float[]> getBoxes() {
        if (boxes != null) return boxes;
        List<float[]> out = new ArrayList<>();
        long[] left = cubes.clone();
        for (int y = 0; y < SIZE; y++) for (int z = 0; z < SIZE; z++) for (int x = 0; x < SIZE; x++) {
            if ((left[y] & bit(x, z)) == 0) continue;
            int x2 = x;
            while (x2 + 1 < SIZE && (left[y] & bit(x2 + 1, z)) != 0) x2++;
            long row = 0;
            for (int i = x; i <= x2; i++) row |= bit(i, 0);
            int z2 = z;
            while (z2 + 1 < SIZE && (left[y] >>> (z2 + 1) * SIZE & row) == row) z2++;
            long area = 0;
            for (int i = z; i <= z2; i++) area |= row << i * SIZE;
            int y2 = y;
            while (y2 + 1 < SIZE && (left[y2 + 1] & area) == area) y2++;
            for (int i = y; i <= y2; i++) left[i] &= ~area;
            out.add(new float[] { x / 8F, y / 8F, z / 8F, (x2 + 1) / 8F, (y2 + 1) / 8F, (z2 + 1) / 8F });
        }
        boxes = out;
        return out;
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        Block saved = Block.getBlockFromName(nbt.getString("block"));
        block = saved == null || saved == Blocks.air ? Blocks.stone : saved;
        meta = nbt.getInteger("meta");
        int[] data = nbt.getIntArray("cubes");
        if (data.length == SIZE * 2)
            for (int i = 0; i < SIZE; i++) cubes[i] = (long) data[i * 2] << 32 | data[i * 2 + 1] & 0xFFFFFFFFL;
        boxes = null;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setString("block", Block.blockRegistry.getNameForObject(block));
        nbt.setInteger("meta", meta);
        int[] data = new int[SIZE * 2];
        for (int i = 0; i < SIZE; i++) {
            data[i * 2] = (int) (cubes[i] >> 32);
            data[i * 2 + 1] = (int) cubes[i];
        }
        nbt.setIntArray("cubes", data);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        writeToNBT(nbt);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
        worldObj.markBlockRangeForRenderUpdate(xCoord, yCoord, zCoord, xCoord, yCoord, zCoord);
    }
}
