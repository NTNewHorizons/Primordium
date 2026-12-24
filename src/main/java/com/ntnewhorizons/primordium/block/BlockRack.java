package com.ntnewhorizons.primordium.block;

import java.util.function.Supplier;

import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;

/** Hangs on the wall behind it */
public class BlockRack extends BlockMachine {

    private final float depth;

    public BlockRack(String name, Supplier<TileEntity> tile, float depth) {
        super(name, Material.wood, tile);
        this.depth = depth;
        withFront();
        bounds(0, 0, 1 - depth, 1, 1, 1);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int side = world.getBlockMetadata(x, y, z);
        setBlockBounds(
            side == 4 ? 1 - depth : 0,
            0,
            side == 2 ? 1 - depth : 0,
            side == 5 ? depth : 1,
            1,
            side == 3 ? depth : 1);
    }

    @Override
    public void setBlockBoundsForItemRender() {
        setBlockBounds(0, 0, 0.5F - depth / 2, 1, 1, 0.5F + depth / 2);
    }
}
