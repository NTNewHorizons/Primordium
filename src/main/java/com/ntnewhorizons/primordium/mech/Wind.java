package com.ntnewhorizons.primordium.mech;

import java.util.Random;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class Wind {

    /** 0 to 15, changes slowly over the day and is stronger in a storm */
    public static int get(World world) {
        long time = world.getTotalWorldTime();
        long step = time / 6000;
        float part = time % 6000 / 6000F;
        float wind = at(world, step) * (1 - part) + at(world, step + 1) * part;
        if (world.isRaining()) wind += 3;
        if (world.isThundering()) wind += 3;
        return MathHelper.clamp_int((int) wind, 0, 15);
    }

    private static float at(World world, long step) {
        return new Random(
            world.getWorldInfo()
                .getSeed() ^ step * 341873128712L).nextFloat()
            * 10;
    }
}
