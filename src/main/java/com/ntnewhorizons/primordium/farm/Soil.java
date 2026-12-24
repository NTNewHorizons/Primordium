package com.ntnewhorizons.primordium.farm;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

/** Nitrogen, phosphorus and potassium of worked farmland. Land nobody asked about is full. */
public class Soil extends WorldSavedData {

    private static final String NAME = "primordium_soil";
    private static final int FULL = 100;
    /** Points a resting field gets back per day */
    private static final int REST = 3;

    private final Map<Long, int[]> fields = new HashMap<>();

    public Soil(String name) {
        super(name);
    }

    private static Soil of(World world) {
        Soil soil = (Soil) world.perWorldStorage.loadData(Soil.class, NAME);
        if (soil == null) {
            soil = new Soil(NAME);
            world.perWorldStorage.setData(NAME, soil);
        }
        return soil;
    }

    private static long key(int x, int y, int z) {
        return (x & 0x3FFFFFFL) << 34 | (z & 0x3FFFFFFL) << 8 | y & 0xFF;
    }

    /** N, P and K from 0 to 100 */
    public static int[] get(World world, int x, int y, int z) {
        int[] field = of(world).fields.get(key(x, y, z));
        if (field == null) return new int[] { FULL, FULL, FULL };
        int rest = ((int) (world.getTotalWorldTime() / 24000) - field[3]) * REST;
        return new int[] { Math.min(FULL, field[0] + rest), Math.min(FULL, field[1] + rest),
            Math.min(FULL, field[2] + rest) };
    }

    public static void change(World world, int x, int y, int z, int n, int p, int k) {
        int[] now = get(world, x, y, z);
        int[] field = { clamp(now[0] + n), clamp(now[1] + p), clamp(now[2] + k),
            (int) (world.getTotalWorldTime() / 24000) };
        Soil soil = of(world);
        if (field[0] == FULL && field[1] == FULL && field[2] == FULL) soil.fields.remove(key(x, y, z));
        else soil.fields.put(key(x, y, z), field);
        soil.markDirty();
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(FULL, value));
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        int[] data = nbt.getIntArray("fields");
        for (int i = 0; i + 5 < data.length; i += 6) {
            fields.put(
                (long) data[i] << 32 | data[i + 1] & 0xFFFFFFFFL,
                new int[] { data[i + 2], data[i + 3], data[i + 4], data[i + 5] });
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        int[] data = new int[fields.size() * 6];
        int i = 0;
        for (Map.Entry<Long, int[]> entry : fields.entrySet()) {
            data[i++] = (int) (entry.getKey() >> 32);
            data[i++] = (int) (long) entry.getKey();
            for (int value : entry.getValue()) data[i++] = value;
        }
        nbt.setIntArray("fields", data);
    }
}
