package com.ntnewhorizons.primordium.building;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.block.BlockTile;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockCarved extends BlockTile {

    public static int renderId;

    public BlockCarved() {
        super("carved", Material.rock);
        setHardness(1.5F);
        setCreativeTab(null);
        setLightOpacity(0);
    }

    private static TileCarved tile(IBlockAccess world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TileCarved ? (TileCarved) tile : null;
    }

    private static AxisAlignedBB bounds(float[] s, int x, int y, int z) {
        return AxisAlignedBB.getBoundingBox(x + s[0], y + s[1], z + s[2], x + s[3], y + s[4], z + s[5]);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileCarved();
    }

    @Override
    public float getBlockHardness(World world, int x, int y, int z) {
        TileCarved tile = tile(world, x, y, z);
        return tile == null ? blockHardness : tile.block.getBlockHardness(world, x, y, z);
    }

    /** Cut stone is wasted */
    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        return new ArrayList<>();
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
        TileCarved tile = tile(world, x, y, z);
        return tile == null ? null : new ItemStack(tile.block, 1, tile.meta);
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list,
        Entity entity) {
        TileCarved tile = tile(world, x, y, z);
        if (tile == null) return;
        for (float[] size : tile.getBoxes()) {
            AxisAlignedBB bounds = bounds(size, x, y, z);
            if (bounds.intersectsWith(mask)) list.add(bounds);
        }
    }

    /** Lets the player reach through the holes */
    @Override
    public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 from, Vec3 to) {
        TileCarved tile = tile(world, x, y, z);
        if (tile == null) return super.collisionRayTrace(world, x, y, z, from, to);
        MovingObjectPosition best = null;
        for (float[] size : tile.getBoxes()) {
            MovingObjectPosition hit = bounds(size, x, y, z).calculateIntercept(from, to);
            if (hit != null && (best == null || hit.hitVec.squareDistanceTo(from) < best.hitVec.squareDistanceTo(from)))
                best = hit;
        }
        return best == null ? null : new MovingObjectPosition(x, y, z, best.sideHit, best.hitVec);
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
    public int getRenderType() {
        return renderId;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {}

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return Blocks.stone.getIcon(side, 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        TileCarved tile = tile(world, x, y, z);
        return tile == null ? getIcon(side, 0) : tile.block.getIcon(side, tile.meta);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        TileCarved tile = tile(world, x, y, z);
        return tile == null ? 0xFFFFFF : tile.block.getRenderColor(tile.meta);
    }
}
