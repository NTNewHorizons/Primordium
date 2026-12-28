package com.ntnewhorizons.primordium.block;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.gui.GuiHandler;
import com.ntnewhorizons.primordium.item.ItemFirestarter;
import com.ntnewhorizons.primordium.tile.TileForge;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Metadata 1 is lit */
public class BlockForge extends BlockTile implements IIgnitable {

    @SideOnly(Side.CLIENT)
    private IIcon lit;

    public BlockForge() {
        super("forge", Material.ground);
        setCreativeTab(null);
        setHardness(1F);
        setStepSound(soundTypeGravel);
        setBlockBounds(0, 0, 0, 1, 0.875F, 1);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileForge();
    }

    public boolean start(World world, int x, int y, int z, int charcoal) {
        TileForge forge = (TileForge) world.getTileEntity(x, y, z);
        if (forge == null) return false;
        forge.fillFuel(charcoal);
        return forge.light();
    }

    @Override
    public boolean ignite(World world, int x, int y, int z) {
        TileForge forge = (TileForge) world.getTileEntity(x, y, z);
        return forge != null && forge.light();
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) == 1 ? 13 : 0;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof ItemFirestarter) return false;
        if (world.isRemote) return true;
        if (ItemFirestarter.isFlint(held) && world.getBlockMetadata(x, y, z) == 0 && ignite(world, x, y, z))
            return true;
        if (ItemFirestarter.isFlint(held)) BlockCharcoal.explain(world, x, y, z, player);
        player.openGui(Primordium.instance, GuiHandler.FORGE, world, x, y, z);
        return true;
    }

    @Override
    public void onEntityWalking(World world, int x, int y, int z, net.minecraft.entity.Entity entity) {
        if (!world.isRemote && world.getBlockMetadata(x, y, z) == 1
            && entity instanceof net.minecraft.entity.EntityLivingBase) entity.setFire(2);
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
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        if (world.getBlockMetadata(x, y, z) != 1) return;
        world.spawnParticle(
            "flame",
            x + 0.2 + rand.nextFloat() * 0.6,
            y + 0.95,
            z + 0.2 + rand.nextFloat() * 0.6,
            0,
            0.01,
            0);
        world.spawnParticle(
            "smoke",
            x + 0.2 + rand.nextFloat() * 0.6,
            y + 1,
            z + 0.2 + rand.nextFloat() * 0.6,
            0,
            0.05,
            0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon(Primordium.MODID + ":charcoal_pile");
        lit = register.registerIcon(Primordium.MODID + ":forge_lit");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return meta == 1 ? lit : blockIcon;
    }
}
