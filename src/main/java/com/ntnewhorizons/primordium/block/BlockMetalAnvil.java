package com.ntnewhorizons.primordium.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.gui.GuiHandler;
import com.ntnewhorizons.primordium.tile.TileAnvil;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Uses the vanilla anvil's shape */
public class BlockMetalAnvil extends BlockAnvil implements IAnvil, Shapes.IShaped {

    private final String name;
    private final int tier;

    @SideOnly(Side.CLIENT)
    private IIcon top;

    public BlockMetalAnvil(String metal, int tier) {
        this.name = "anvil_" + metal;
        this.tier = tier;
        setBlockName(Primordium.MODID + "." + name);
        setCreativeTab(Primordium.TAB);
        setHardness(4F);
        setResistance(500F);
        setStepSound(soundTypeAnvil);
    }

    @Override
    public java.util.List<Shapes.Box> getBoxes(IBlockAccess world, int x, int y, int z, int meta) {
        return Shapes.get("anvil", (meta & 1) == 0 ? 2 : 4);
    }

    @Override
    public int getRenderType() {
        return Shapes.renderId;
    }

    @Override
    public int getTier() {
        return tier;
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileAnvil();
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof IInventory) {
            IInventory inv = (IInventory) tile;
            for (int i = 0; i < inv.getSizeInventory(); i++) BlockTile.drop(world, x, y, z, inv.getStackInSlot(i));
        }
        super.breakBlock(world, x, y, z, block, meta);
        world.removeTileEntity(x, y, z);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        if (!world.isRemote) player.openGui(Primordium.instance, GuiHandler.ANVIL, world, x, y, z);
        return true;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {}

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon(Primordium.MODID + ":" + name);
        top = register.registerIcon(Primordium.MODID + ":" + name + "_top");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side == 1 ? top : blockIcon;
    }
}
