package com.ntnewhorizons.primordium.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.heat.Metal;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Metal decoration, one grey texture per shape in the colour of the metal */
public class BlockTint {

    private static void setup(Block block, String shape, Metal metal) {
        block.setBlockName(Primordium.MODID + "." + shape + "_" + metal.id())
            .setCreativeTab(Primordium.TAB)
            .setHardness(4F)
            .setResistance(20F)
            .setStepSound(Block.soundTypeMetal);
    }

    public static class Bars extends BlockPane {

        private final int color;

        public Bars(Metal metal) {
            super("iron_bars", "iron_bars", Material.iron, true);
            color = metal.color;
            setup(this, "bars", metal);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public int getRenderColor(int meta) {
            return color;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
            return color;
        }
    }

    public static class Trapdoor extends BlockTrapDoor {

        private final int color;

        public Trapdoor(Metal metal) {
            super(Material.wood);
            color = 0xFFFFFF;
            setup(this, "trapdoor", metal);
            setBlockTextureName(Primordium.MODID + ":trapdoor_" + metal.id());
            disableStats();
        }

        @Override
        @SideOnly(Side.CLIENT)
        public int getRenderColor(int meta) {
            return color;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
            return color;
        }
    }

    /** Climbable */
    public static class Chain extends Block {

        private final int color;

        public Chain(Metal metal) {
            super(Material.circuits);
            color = metal.color;
            setup(this, "chain", metal);
            setBlockTextureName(Primordium.MODID + ":metal_chain");
            setBlockBounds(0.35F, 0, 0.35F, 0.65F, 1, 0.65F);
            setHardness(1F);
        }

        @Override
        public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
            return true;
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
            return null;
        }

        @Override
        public int getRenderType() {
            return 1;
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
        public int getRenderColor(int meta) {
            return color;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
            return color;
        }
    }

    public static class Lamp extends BlockMachine {

        private final int color;
        private final String texture;

        public Lamp(Metal metal) {
            super("lamp", Material.circuits, com.ntnewhorizons.primordium.tile.TileLamp::new);
            color = 0xFFFFFF;
            texture = "primordium:metal_" + metal.id();
            setup(this, "lamp", metal);
            setHardness(0.5F);
            bounds(0.3, 0, 0.3, 0.7, 0.55, 0.7).glow(15);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public int getRenderColor(int meta) {
            return color;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
            return getLightValue(world, x, y, z) > 0 ? 0xFFFFFF : color;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister register) {
            blockIcon = register.registerIcon(texture);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int meta) {
            return blockIcon;
        }
    }

    public static class Item extends ItemBlock {

        public Item(Block block) {
            super(block);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public int getColorFromItemStack(ItemStack stack, int pass) {
            return field_150939_a.getRenderColor(0);
        }
    }
}
