package com.ntnewhorizons.primordium.block;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.gui.GuiHandler;
import com.ntnewhorizons.primordium.item.ItemFirestarter;
import com.ntnewhorizons.primordium.tile.TileFirepit;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Metadata 1 is lit */
public class BlockFirepit extends BlockTile implements IIgnitable {

    @SideOnly(Side.CLIENT)
    private IIcon lit;

    public BlockFirepit() {
        super("firepit", Material.wood);
        setCreativeTab(null);
        setHardness(0.5F);
        setStepSound(soundTypeWood);
        setBlockBounds(0.1F, 0, 0.1F, 0.9F, 0.2F, 0.9F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileFirepit();
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) == 1 ? 14 : 0;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof ItemFirestarter) return false;
        if (world.isRemote) return true;
        if (ItemFirestarter.isFlint(held) && world.getBlockMetadata(x, y, z) == 0 && ignite(world, x, y, z))
            return true;
        player.openGui(Primordium.instance, GuiHandler.FIREPIT, world, x, y, z);
        return true;
    }

    @Override
    public boolean ignite(World world, int x, int y, int z) {
        TileFirepit pit = (TileFirepit) world.getTileEntity(x, y, z);
        return pit != null && pit.light();
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, net.minecraft.entity.Entity entity) {
        if (!world.isRemote && world.getBlockMetadata(x, y, z) == 1
            && entity instanceof net.minecraft.entity.EntityLivingBase) entity.setFire(2);
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return Items.stick;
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
        for (int i = 0; i < 3; i++) {
            double px = x + 0.3 + rand.nextFloat() * 0.4;
            double pz = z + 0.3 + rand.nextFloat() * 0.4;
            world.spawnParticle("flame", px, y + 0.25, pz, 0, 0.01, 0);
            world.spawnParticle("smoke", px, y + 0.4, pz, 0, 0.04, 0);
        }
        if (rand.nextInt(10) == 0)
            world.playSound(x + 0.5, y + 0.5, z + 0.5, "fire.fire", 0.6F, 0.7F + rand.nextFloat() * 0.6F, false);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon(Primordium.MODID + ":firepit");
        lit = register.registerIcon(Primordium.MODID + ":firepit_lit");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return meta == 1 ? lit : blockIcon;
    }
}
