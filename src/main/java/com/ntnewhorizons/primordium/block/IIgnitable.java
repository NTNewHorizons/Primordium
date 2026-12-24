package com.ntnewhorizons.primordium.block;

import net.minecraft.world.World;

public interface IIgnitable {

    /** Returns true if it burns now */
    boolean ignite(World world, int x, int y, int z);
}
