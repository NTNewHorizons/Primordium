package com.ntnewhorizons.primordium.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A stone, stick or small ore lying on the ground */
public class BlockGroundStone extends BlockPrim {

    private static final String[] ORE_SHAPES = { "malachite", "hematite", "limonite", "garnierite", "tetrahedrite",
        "bismuthinite", "magnetite", "cassiterite", "sphalerite" };

    private final ItemStack item;
    private final String name;
    /** Left, top and size of the solid part of an ore's picture, null when the whole picture is solid */
    int[] window;
    @SideOnly(Side.CLIENT)
    private IIcon surface;

    public BlockGroundStone(String name, ItemStack item) {
        super("ground_" + name, Material.circuits);
        this.item = item;
        this.name = name;
        if (name.equals("lead")) window = new int[] { 6, 6, 5 };
        else if (name.equals("zinc")) window = new int[] { 4, 5, 5 };
        else if (name.equals("sulfur")) window = new int[] { 6, 4, 6 };
        else if (!name.equals("rock") && !name.equals("stick")) window = new int[] { 6, 5, 6 };
        setCreativeTab(null);
        setHardness(0F);
        setStepSound(soundTypeStone);
        if (name.equals("stick")) setBlockBounds(0.15F, 0, 0.4F, 0.85F, 0.08F, 0.55F);
        else setBlockBounds(0.3F, 0, 0.3F, 0.7F, 0.14F, 0.7F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon(Primordium.MODID + ":ground_" + name);
        surface = name.equals("stick") ? register.registerIcon(Primordium.MODID + ":loose_stick") : blockIcon;
    }

    @SideOnly(Side.CLIENT)
    IIcon getSurface() {
        return name.equals("rock") ? Blocks.stone.getIcon(1, 0) : surface;
    }

    @SideOnly(Side.CLIENT)
    GroundModel getShape(int roll) {
        if (name.equals("rock")) return GroundModel.get("ground/rock_" + (roll % 3 + 1));
        if (name.equals("stick")) return GroundModel.get("ground/stick" + (roll % 4 + 1));
        if (name.equals("copper") || name.equals("gold")) return GroundModel.get("ground/native_" + name);
        return GroundModel.get("ground/" + ORE_SHAPES[(item.getItemDamage() + roll % 2) % ORE_SHAPES.length]);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        if (!world.isRemote) {
            world.setBlockToAir(x, y, z);
            ItemStack stack = item.copy();
            if (!player.inventory.addItemStackToInventory(stack)) BlockTile.drop(world, x, y, z, stack);
            player.inventoryContainer.detectAndSendChanges();
            world.playSoundAtEntity(player, "random.pop", 0.2F, 1.6F);
        }
        return true;
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return item.getItem();
    }

    @Override
    public int damageDropped(int meta) {
        return item.getItemDamage();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return item.getItem();
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z) && World.doesBlockHaveSolidTopSurface(world, x, y - 1, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
        if (!World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) {
            dropBlockAsItem(world, x, y, z, 0, 0);
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public int getRenderType() {
        return Shapes.flatId;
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
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return true;
    }

    @Override
    public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
        return true;
    }
}
