package com.ntnewhorizons.primordium.block;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.item.ItemFirestarter;
import com.ntnewhorizons.primordium.tile.TileBloomery;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Metadata: side of the door, 8 more when it burns. The chimney stands behind the door. */
public class BlockBloomery extends BlockTile implements IIgnitable {

    @SideOnly(Side.CLIENT)
    private IIcon front;
    @SideOnly(Side.CLIENT)
    private IIcon frontLit;

    public BlockBloomery() {
        super("bloomery", Material.rock);
        setHardness(2F);
        setResistance(10F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileBloomery();
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) >= 8 ? 14 : 0;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int facing = MathHelper.floor_double(placer.rotationYaw * 4F / 360F + 0.5) & 3;
        world.setBlockMetadataWithNotify(x, y, z, new int[] { 2, 5, 3, 4 }[facing], 3);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof ItemFirestarter) return false;
        if (world.isRemote) return true;
        TileBloomery tile = (TileBloomery) world.getTileEntity(x, y, z);
        if (ItemFirestarter.isFlint(held)) tile.light();
        player.addChatMessage(tile.getStatus());
        return true;
    }

    @Override
    public boolean ignite(World world, int x, int y, int z) {
        TileBloomery tile = (TileBloomery) world.getTileEntity(x, y, z);
        return tile != null && tile.light();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon(Primordium.MODID + ":bloomery");
        front = register.registerIcon(Primordium.MODID + ":bloomery_front");
        frontLit = register.registerIcon(Primordium.MODID + ":bloomery_front_lit");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        int door = meta % 8 == 0 ? 3 : meta % 8;
        if (side != door) return blockIcon;
        return meta >= 8 ? frontLit : front;
    }
}
