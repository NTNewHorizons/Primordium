package com.ntnewhorizons.primordium.block;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.gui.GuiHandler;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.tile.TileAnvil;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockStoneAnvil extends BlockTile implements IAnvil {

    public BlockStoneAnvil() {
        super("anvil_stone", Material.rock);
        setCreativeTab(null);
        setHardness(1.5F);
        setResistance(10F);
        setBlockBounds(0, 0, 0, 1, 0.9F, 1);
    }

    @Override
    public int getTier() {
        return 0;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileAnvil();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        if (!world.isRemote) player.openGui(Primordium.instance, GuiHandler.ANVIL, world, x, y, z);
        return true;
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return PItems.rock;
    }

    @Override
    public int quantityDropped(Random rand) {
        return 2 + rand.nextInt(3);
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
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon(Primordium.MODID + ":anvil_stone_top");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side == 1 ? blockIcon : Blocks.stone.getIcon(side, 0);
    }
}
