package com.ntnewhorizons.primordium.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.item.ItemFirestarter;
import com.ntnewhorizons.primordium.tile.TileForge;

/** Metadata is the number of layers minus one */
public class BlockCharcoal extends BlockPrim implements IIgnitable {

    public BlockCharcoal() {
        super("charcoal_pile", Material.ground);
        setCreativeTab(null);
        setHardness(0.8F);
        setHarvestLevel("shovel", 0);
        setStepSound(soundTypeGravel);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() instanceof ItemFirestarter) return false;
        if (ItemFirestarter.isFlint(held)) {
            if (!world.isRemote && !ignite(world, x, y, z)) explain(world, x, y, z, player);
            return true;
        }
        int meta = world.getBlockMetadata(x, y, z);
        if (!isCharcoal(held) || meta >= 7) return false;
        if (!world.isRemote) {
            world.setBlockMetadataWithNotify(x, y, z, meta + 1, 3);
            place(world, x, y, z, held, player);
        }
        return true;
    }

    public static boolean isCharcoal(ItemStack stack) {
        return stack != null && stack.getItem() == Items.coal && stack.getItemDamage() == 1;
    }

    /** The first layer, on the ground or on a full pile */
    public boolean start(World world, int x, int y, int z, ItemStack held, EntityPlayer player) {
        boolean full = world.getBlock(x, y, z) == this && world.getBlockMetadata(x, y, z) == 7;
        if (!full && !World.doesBlockHaveSolidTopSurface(world, x, y, z) || !world.isAirBlock(x, y + 1, z)
            || !player.canPlayerEdit(x, y + 1, z, 1, held)) return false;
        if (!world.isRemote) {
            world.setBlock(x, y + 1, z, this, 0, 3);
            place(world, x, y + 1, z, held, player);
        }
        return true;
    }

    private void place(World world, int x, int y, int z, ItemStack held, EntityPlayer player) {
        world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "dig.gravel", 1F, 0.8F);
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0)
            player.inventory.mainInventory[player.inventory.currentItem] = null;
        player.inventoryContainer.detectAndSendChanges();
    }

    private static boolean isPit(World world, int x, int y, int z) {
        return BlockTile.rock(world, x, y - 1, z) && BlockTile.rockSides(world, x, y, z);
    }

    /** Tells why a full pile or a forge doesn't light */
    public static void explain(World world, int x, int y, int z, EntityPlayer player) {
        Block block = world.getBlock(x, y, z);
        TileEntity tile = world.getTileEntity(x, y, z);
        boolean open = block == PBlocks.charcoal ? world.getBlockMetadata(x, y, z) >= 6 && !isPit(world, x, y, z)
            : tile instanceof TileForge && !((TileForge) tile).canBurn();
        if (open) player.addChatMessage(new ChatComponentTranslation("chat.primordium.forge.pit"));
    }

    /** A nearly full pile in a stone pit becomes a forge */
    @Override
    public boolean ignite(World world, int x, int y, int z) {
        int layers = world.getBlockMetadata(x, y, z) + 1;
        if (layers < 7 || !isPit(world, x, y, z)) return false;
        world.setBlock(x, y, z, PBlocks.forge, 1, 3);
        return PBlocks.forge.start(world, x, y, z, layers);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        setBlockBounds(0, 0, 0, 1, (world.getBlockMetadata(x, y, z) + 1) / 8F, 1);
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, net.minecraft.util.AxisAlignedBB mask,
        java.util.List list, net.minecraft.entity.Entity entity) {
        setBlockBoundsBasedOnState(world, x, y, z);
        super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
        if (!world.isRemote && !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)
            && world.getBlock(x, y - 1, z) != this) {
            dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return Items.coal;
    }

    @Override
    public int damageDropped(int meta) {
        return 1;
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random random) {
        return meta + 1;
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
