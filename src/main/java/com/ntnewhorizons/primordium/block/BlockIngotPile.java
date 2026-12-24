package com.ntnewhorizons.primordium.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;

import com.ntnewhorizons.primordium.heat.Meltable;
import com.ntnewhorizons.primordium.recipe.Recipes;
import com.ntnewhorizons.primordium.tile.TileMachine;

/** Up to 64 ingots, the more there are the higher it gets */
public class BlockIngotPile extends BlockMachine {

    public BlockIngotPile() {
        super("ingot_pile", Material.iron, Tile::new);
        bounds(0, 0, 0, 1, 1, 1);
        setCreativeTab(null);
        setHardness(1F);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        ItemStack stack = tile instanceof Tile ? ((Tile) tile).slots[0] : null;
        setBlockBounds(0, 0, 0, 1, stack == null ? 0.125F : Math.max(1, (stack.stackSize + 7) / 8) / 8F, 1);
    }

    @Override
    public java.util.List<Shapes.Box> getBoxes(IBlockAccess world, int x, int y, int z, int meta) {
        TileEntity tile = world == null ? null : world.getTileEntity(x, y, z);
        ItemStack stack = tile instanceof Tile ? ((Tile) tile).slots[0] : null;
        Meltable melt = Meltable.of(stack);
        return Shapes.ingots(stack == null ? 1 : stack.stackSize, melt == null ? null : melt.metal);
    }

    @Override
    public int getRenderType() {
        return Shapes.renderId;
    }

    @Override
    public net.minecraft.item.Item getItemDropped(int meta, java.util.Random rand, int fortune) {
        return null;
    }

    public static class Tile extends TileMachine {

        public Tile() {
            super(1, 0);
        }

        @Override
        public int[][] getLayout() {
            return new int[0][];
        }

        @Override
        public boolean hasGui() {
            return false;
        }

        @Override
        public boolean isItemValidForSlot(int slot, ItemStack stack) {
            return Recipes.isIngot(stack);
        }

        @Override
        public boolean click(EntityPlayer player, ItemStack held, int side, float hx, float hy, float hz) {
            if (held != null && Recipes.isIngot(held)) {
                int amount = player.isSneaking() ? held.stackSize : 1;
                ItemStack add = held.copy();
                add.stackSize = Math.min(amount, 64 - (slots[0] == null ? 0 : slots[0].stackSize));
                if (add.stackSize > 0 && addTo(0, add)) held.stackSize -= add.stackSize;
            } else if (slots[0] != null) {
                give(player, slots[0].splitStack(1));
                if (slots[0].stackSize <= 0) {
                    slots[0] = null;
                    worldObj.setBlockToAir(xCoord, yCoord, zCoord);
                    return true;
                }
            }
            sync();
            return true;
        }
    }
}
