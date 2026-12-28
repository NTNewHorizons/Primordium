package com.ntnewhorizons.primordium.building;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.block.BlockPrim;
import com.ntnewhorizons.primordium.block.IIgnitable;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.item.ItemFirestarter;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.tile.TileMachine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Small blocks without a tile entity */
public class Simple {

    private static void useOne(EntityPlayer player) {
        if (player.capabilities.isCreativeMode) return;
        player.getHeldItem().stackSize--;
        if (player.getHeldItem().stackSize <= 0) player.inventory.mainInventory[player.inventory.currentItem] = null;
        player.inventoryContainer.detectAndSendChanges();
    }

    private static void fall(World world, int x, int y, int z, Block block) {
        block.dropBlockAsItem(world, x, y, z, 0, 0);
        world.setBlockToAir(x, y, z);
    }

    /** Anything that doesn't fill its block */
    private abstract static class Partial extends BlockPrim {

        Partial(String name, Material material) {
            super(name, material);
            setLightOpacity(0);
        }

        @Override
        public boolean isOpaqueCube() {
            return false;
        }

        @Override
        public boolean renderAsNormalBlock() {
            return false;
        }
    }

    /** Hurts whatever walks into it, right click pulls it out */
    public static class Spear extends Partial {

        public Spear() {
            super("planted_spear", Material.wood);
            setHardness(0.5F);
            setStepSound(soundTypeWood);
            setBlockBounds(0.3F, 0, 0.3F, 0.7F, 0.95F, 0.7F);
            setCreativeTab(null);
        }

        @Override
        public boolean canPlaceBlockAt(World world, int x, int y, int z) {
            return super.canPlaceBlockAt(world, x, y, z) && World.doesBlockHaveSolidTopSurface(world, x, y - 1, z);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
            if (!World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) fall(world, x, y, z, this);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
            float hy, float hz) {
            if (world.isRemote) return true;
            world.setBlockToAir(x, y, z);
            TileMachine.give(player, new ItemStack(PItems.spear));
            return true;
        }

        @Override
        public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
            if (entity instanceof EntityLivingBase) entity.attackEntityFrom(DamageSource.cactus, 3);
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
            return null;
        }

        @Override
        public Item getItemDropped(int meta, Random rand, int fortune) {
            return PItems.spear;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public Item getItem(World world, int x, int y, int z) {
            return PItems.spear;
        }

        @Override
        public int getRenderType() {
            return 1;
        }
    }

    /** Burns down after a few days, any flame lights it again */
    public static class Torch extends BlockTorch implements IIgnitable {

        private final boolean lit;

        public Torch(boolean lit) {
            this.lit = lit;
            setBlockName(Primordium.MODID + (lit ? ".torch" : ".torch_out"));
            setBlockTextureName(lit ? "torch_on" : Primordium.MODID + ":torch_out");
            setCreativeTab(lit ? Primordium.TAB : null);
            setStepSound(soundTypeWood);
            setTickRandomly(false);
            if (lit) setLightLevel(0.9F);
        }

        private static void change(World world, int x, int y, int z, Block to) {
            world.setBlock(x, y, z, to, world.getBlockMetadata(x, y, z), 3);
        }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            super.onBlockAdded(world, x, y, z);
            if (lit && Config.torchDays > 0 && world.getBlock(x, y, z) == this)
                world.scheduleBlockUpdate(x, y, z, this, Config.torchDays * 24000);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random rand) {
            if (lit && !world.isRemote) change(world, x, y, z, PBlocks.torchOut);
        }

        @Override
        public boolean ignite(World world, int x, int y, int z) {
            if (lit) return false;
            change(world, x, y, z, PBlocks.torch);
            return true;
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
            float hy, float hz) {
            ItemStack held = player.getHeldItem();
            if (held == null) return false;
            if (!lit && ItemFirestarter.isFlint(held)) {
                if (!world.isRemote) ignite(world, x, y, z);
                return true;
            }
            if (!lit || held.getItem() != Item.getItemFromBlock(PBlocks.torchOut)) return false;
            if (!world.isRemote) {
                useOne(player);
                TileMachine.give(player, new ItemStack(PBlocks.torch));
            }
            return true;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
            if (lit) super.randomDisplayTick(world, x, y, z, rand);
        }
    }

    /** Slows down whatever walks through it, two of them and a large hide make a bed */
    public static class Thatch extends Partial {

        public Thatch() {
            super("thatch", Material.grass);
            setHardness(0.6F);
            setStepSound(soundTypeGrass);
            setLightOpacity(255);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
            float hy, float hz) {
            ItemStack held = player.getHeldItem();
            if (held == null || held.getItem() != PItems.material.get("raw_hide_large")) return false;
            if (!world.isRemote && PBlocks.strawBed.make(world, x, y, z, player)) useOne(player);
            return true;
        }

        @Override
        public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
            entity.motionX *= 0.6;
            entity.motionZ *= 0.6;
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
            return null;
        }
    }

    /** Puts one more of the held block under the lowest one of the column */
    private static boolean extend(World world, int x, int y, int z, EntityPlayer player, Block block) {
        if (player.getHeldItem() == null || player.getHeldItem()
            .getItem() != Item.getItemFromBlock(block)) return false;
        int below = y;
        while (world.getBlock(x, below, z) == block) below--;
        if (below < 1 || !world.isAirBlock(x, below, z)) return true;
        if (!world.isRemote) {
            world.setBlock(x, below, z, block, world.getBlockMetadata(x, y, z), 3);
            useOne(player);
        }
        world.playSoundEffect(x + 0.5, below + 0.5, z + 0.5, "step.ladder", 0.8F, 1F);
        return true;
    }

}
