package com.ntnewhorizons.primordium.block;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public abstract class BlockTile extends BlockPrim implements ITileEntityProvider {

    public BlockTile(String name, Material material) {
        super(name, material);
        isBlockContainer = true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof IInventory) {
            IInventory inv = (IInventory) tile;
            for (int i = 0; i < inv.getSizeInventory(); i++) drop(world, x, y, z, inv.getStackInSlot(i));
        }
        super.breakBlock(world, x, y, z, block, meta);
        world.removeTileEntity(x, y, z);
    }

    public static void drop(World world, int x, int y, int z, ItemStack stack) {
        if (stack == null || world.isRemote) return;
        EntityItem entity = new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, stack.copy());
        entity.delayBeforeCanPickup = 10;
        world.spawnEntityInWorld(entity);
    }

    public static boolean solid(World world, int x, int y, int z) {
        return world.getBlock(x, y, z)
            .isNormalCube(world, x, y, z);
    }

    /** Stone, cobblestone, bricks */
    public static boolean rock(World world, int x, int y, int z) {
        return solid(world, x, y, z) && world.getBlock(x, y, z)
            .getMaterial() == Material.rock;
    }

    public static boolean rockSides(World world, int x, int y, int z) {
        return rock(world, x - 1, y, z) && rock(world, x + 1, y, z)
            && rock(world, x, y, z - 1)
            && rock(world, x, y, z + 1);
    }

    public static boolean walled(World world, int x, int y, int z) {
        return solid(world, x, y - 1, z) && walledSides(world, x, y, z);
    }

    public static boolean walledSides(World world, int x, int y, int z) {
        return solid(world, x - 1, y, z) && solid(world, x + 1, y, z)
            && solid(world, x, y, z - 1)
            && solid(world, x, y, z + 1);
    }
}
