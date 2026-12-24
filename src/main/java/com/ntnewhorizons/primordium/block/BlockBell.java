package com.ntnewhorizons.primordium.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class BlockBell extends BlockPrim {

    public BlockBell() {
        super("bell", Material.iron);
        setHardness(2F);
        setStepSound(soundTypeMetal);
        setBlockBounds(0.2F, 0.1F, 0.2F, 0.8F, 1, 0.8F);
    }

    private static void ring(World world, int x, int y, int z) {
        world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "note.pling", 3F, 0.6F);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ring(world, x, y, z);
        return true;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
        if (!world.isRemote && block.canProvidePower() && world.isBlockIndirectlyGettingPowered(x, y, z))
            ring(world, x, y, z);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }
}
