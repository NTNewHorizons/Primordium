package com.ntnewhorizons.primordium.farm;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.item.PItems;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockCrop extends BlockBush {

    public static final int RIPE = 7;
    public final Crop crop;

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockCrop(Crop crop) {
        this.crop = crop;
        crop.block = this;
        setBlockName(Primordium.MODID + ".crop_" + crop.id());
        setTickRandomly(true);
        setBlockBounds(0, 0, 0, 1, 0.8F, 1);
        setCreativeTab(null);
        setHardness(0);
        setStepSound(soundTypeGrass);
        disableStats();
    }

    @Override
    protected boolean canPlaceBlockOn(Block ground) {
        return ground == Blocks.farmland;
    }

    /** How well it does here, 0 to 1.5 */
    public float getComfort(World world, int x, int y, int z) {
        int[] soil = Soil.get(world, x, y - 1, z);
        float food = crop.eats < 0 ? 0.8F : soil[crop.eats] / 100F;
        float water = world.getBlockMetadata(x, y - 1, z) > 0 ? 1.5F : 0.5F;
        return (0.1F + 0.9F * food) * water;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        super.updateTick(world, x, y, z, rand);
        if (world.getBlock(x, y, z) != this) return;
        int meta = world.getBlockMetadata(x, y, z);
        if (meta < RIPE && world.getBlockLightValue(x, y + 1, z) >= 9
            && rand.nextFloat() < 0.18F * getComfort(world, x, y, z)) grow(world, x, y, z);
    }

    public void grow(World world, int x, int y, int z) {
        world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z) + 1, 2);
        int e = crop.eats;
        Soil.change(world, x, y - 1, z, e < 0 ? 3 : e == 0 ? -5 : -1, e == 1 ? -5 : -1, e == 2 ? -5 : -1);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getHeldItem();
        if (held != null && Farming.fertilize(world, x, y - 1, z, held, player)) return true;
        if (world.getBlockMetadata(x, y, z) < RIPE) return false;
        if (!world.isRemote) {
            dropBlockAsItem(world, x, y, z, RIPE, 0);
            world.setBlockToAir(x, y, z);
        }
        return true;
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(PItems.seeds, meta >= RIPE ? 1 + world.rand.nextInt(2) : 1, crop.ordinal()));
        if (meta >= RIPE) drops.add(crop.getProduct(crop.amount + world.rand.nextInt(2 + fortune)));
        return drops;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return PItems.seeds;
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return crop.ordinal();
    }

    @Override
    public int getRenderType() {
        return 6;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        icons = new IIcon[4];
        for (int i = 0; i < 4; i++) icons[i] = register.registerIcon(Primordium.MODID + ":crop_" + crop.id() + "_" + i);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return icons[meta >= RIPE ? 3 : meta / 3];
    }
}
