package com.ntnewhorizons.primordium.farm;

import java.util.List;
import java.util.Random;

import net.minecraft.block.BlockBush;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Metadata is the fruit */
public class BlockFruitSapling extends BlockBush {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockFruitSapling() {
        setBlockName(Primordium.MODID + ".fruit_sapling");
        setCreativeTab(Primordium.TAB);
        setTickRandomly(true);
        setStepSound(soundTypeGrass);
        setBlockBounds(0.1F, 0, 0.1F, 0.9F, 0.8F, 0.9F);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        super.updateTick(world, x, y, z, rand);
        if (!world.isRemote && world.getBlock(x, y, z) == this
            && world.getBlockLightValue(x, y + 1, z) >= 9
            && rand.nextInt(14) == 0) grow(world, x, y, z, rand);
    }

    public boolean grow(World world, int x, int y, int z, Random rand) {
        Fruit fruit = Fruit.values()[world.getBlockMetadata(x, y, z)];
        int height = 3 + rand.nextInt(2);
        for (int i = 1; i <= height + 1; i++) if (!world.isAirBlock(x, y + i, z)) return false;
        for (int dy = height - 1; dy <= height + 1; dy++) {
            int radius = dy == height + 1 ? 1 : 2;
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                if (Math.abs(dx) == radius && Math.abs(dz) == radius || !world.isAirBlock(x + dx, y + dy, z + dz))
                    continue;
                world.setBlock(x + dx, y + dy, z + dz, fruit.block, 0, 3);
            }
        }
        for (int i = 0; i < height; i++) world.setBlock(x, y + i, z, Blocks.log, 0, 3);
        return true;
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (Fruit fruit : Fruit.values()) if (fruit.tree) list.add(new ItemStack(item, 1, fruit.ordinal()));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        icons = new IIcon[16];
        for (Fruit fruit : Fruit.values())
            if (fruit.tree) icons[fruit.ordinal()] = register.registerIcon("primordium:sapling_" + fruit.id());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return icons[meta] == null ? icons[0] : icons[meta];
    }

    public static class ItemSapling extends net.minecraft.item.ItemMultiTexture {

        private static final String[] NAMES = new String[16];

        static {
            for (int i = 0; i < 16; i++) NAMES[i] = Fruit.values()[i].id();
        }

        public ItemSapling(net.minecraft.block.Block block) {
            super(block, block, NAMES);
        }
    }
}
