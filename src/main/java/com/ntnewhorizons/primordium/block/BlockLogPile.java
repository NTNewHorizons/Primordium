package com.ntnewhorizons.primordium.block;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.ntnewhorizons.primordium.item.ItemFirestarter;
import com.ntnewhorizons.primordium.recipe.Recipes;
import com.ntnewhorizons.primordium.tile.TileLogPile;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Metadata: height in quarters, 4 more when it smoulders */
public class BlockLogPile extends BlockTile implements IIgnitable {

    public BlockLogPile() {
        super("log_pile", Material.wood);
        setCreativeTab(null);
        setHardness(1F);
        setStepSound(soundTypeWood);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileLogPile();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof ItemFirestarter) return false;
        // anything else is there to cover the pile
        if (held != null && !Recipes.isLog(held) && !ItemFirestarter.isFlint(held)) return false;
        if (world.isRemote) return true;
        if (ItemFirestarter.isFlint(held)) return ignite(world, x, y, z);
        TileLogPile pile = (TileLogPile) world.getTileEntity(x, y, z);
        if (held != null && pile.add(held)) return true;
        if (held == null) {
            ItemStack log = pile.take();
            com.ntnewhorizons.primordium.tile.TileMachine.give(player, log);
        }
        return true;
    }

    @Override
    public boolean ignite(World world, int x, int y, int z) {
        TileLogPile pile = (TileLogPile) world.getTileEntity(x, y, z);
        return pile != null && pile.light();
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        setBlockBounds(0, 0, 0, 1, (world.getBlockMetadata(x, y, z) % 4 + 1) / 4F, 1);
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, net.minecraft.util.AxisAlignedBB mask,
        java.util.List list, net.minecraft.entity.Entity entity) {
        setBlockBoundsBasedOnState(world, x, y, z);
        super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return null;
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
        return world.getBlockMetadata(x, y, z) % 4 == 3;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        if (world.getBlockMetadata(x, y, z) < 4) return;
        for (int up = 1; up < 4; up++) {
            if (world.isAirBlock(x, y + up, z)) {
                world.spawnParticle("largesmoke", x + rand.nextFloat(), y + up, z + rand.nextFloat(), 0, 0.06, 0);
                return;
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(net.minecraft.client.renderer.texture.IIconRegister register) {}

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return Blocks.log.getIcon(side, 4);
    }
}
