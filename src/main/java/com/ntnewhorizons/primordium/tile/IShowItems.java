package com.ntnewhorizons.primordium.tile;

import net.minecraft.item.ItemStack;

/** Something with items lying or hanging on it */
public interface IShowItems {

    ItemStack[] getShown();

    /** x, y, z inside the block, turn around y, 1 when it lies flat, scale */
    float[] getPlace(int index);
}
