package com.ntnewhorizons.primordium.block;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.item.ItemFirestarter;
import com.ntnewhorizons.primordium.tile.TilePitKiln;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Metadata: 0 only pottery, 1-4 straw, 5-8 logs on top, 9 burning */
public class BlockPitKiln extends BlockTile implements IIgnitable, Shapes.IShaped {

    public static final int BURNING = 9;

    @SideOnly(Side.CLIENT)
    private IIcon straw;

    public BlockPitKiln() {
        super("pit_kiln", Material.circuits);
        setCreativeTab(null);
        setHardness(0.5F);
        setStepSound(soundTypeGrass);
        setBlockBounds(0, 0, 0, 1, 0.1F, 1);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TilePitKiln();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof ItemFirestarter) return false;
        if (world.isRemote) return true;
        TilePitKiln kiln = (TilePitKiln) world.getTileEntity(x, y, z);
        if (ItemFirestarter.isFlint(held)) return ignite(world, x, y, z);
        kiln.click(player, held, hx, hz);
        return true;
    }

    @Override
    public boolean ignite(World world, int x, int y, int z) {
        TilePitKiln kiln = (TilePitKiln) world.getTileEntity(x, y, z);
        return kiln != null && kiln.light();
    }

    private static float height(int meta) {
        if (meta <= 0) return 0.06F;
        return meta >= 8 ? 1F : meta / 8F;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        setBlockBounds(0, 0, 0, 1, height(world.getBlockMetadata(x, y, z)), 1);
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
    public java.util.List<Shapes.Box> getBoxes(IBlockAccess world, int x, int y, int z, int meta) {
        return Shapes.kiln(meta);
    }

    @Override
    public int getRenderType() {
        return Shapes.renderId;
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
    public boolean isFireSource(World world, int x, int y, int z, net.minecraftforge.common.util.ForgeDirection side) {
        return world.getBlockMetadata(x, y, z) == BURNING;
    }

    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z,
        net.minecraftforge.common.util.ForgeDirection side) {
        return world.getBlockMetadata(x, y, z) >= 8;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon(Primordium.MODID + ":kiln_floor");
        straw = register.registerIcon(Primordium.MODID + ":thatch");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta == 0) return blockIcon;
        return meta <= 4 ? straw : Blocks.log.getIcon(side <= 1 ? 2 : side, 4);
    }
}
