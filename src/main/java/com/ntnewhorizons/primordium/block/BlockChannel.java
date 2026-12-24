package com.ntnewhorizons.primordium.block;

import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

/** Leads metal from a crucible to mold tables */
public class BlockChannel extends BlockPrim {

    public BlockChannel() {
        super("channel", Material.rock);
        setHardness(1F);
        setBlockBounds(0, 0, 0, 1, 0.3F, 1);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return side == ForgeDirection.DOWN;
    }
}
