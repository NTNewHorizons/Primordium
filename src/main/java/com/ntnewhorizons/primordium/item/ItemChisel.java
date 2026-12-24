package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.building.TileCarved;
import com.ntnewhorizons.primordium.tile.TileAnvil;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Shapes blocks in the world. Needs a hammer in the inventory, sneak-click the air to change what it cuts. */
public class ItemChisel extends PrimHandTool {

    private static final String[] MODES = { "smooth", "stairs", "slab", "cube" };

    public ItemChisel(PMaterial material) {
        super(ToolType.CHISEL, material, 1F);
    }

    private static int mode(ItemStack stack) {
        return stack.hasTagCompound() ? stack.stackTagCompound.getInteger("mode") % MODES.length : 0;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!player.isSneaking()) return stack;
        if (!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
        stack.stackTagCompound.setInteger("mode", (mode(stack) + 1) % MODES.length);
        if (!world.isRemote)
            player.addChatMessage(new ChatComponentTranslation("chisel.primordium." + MODES[mode(stack)]));
        return stack;
    }

    private static Object[] shapes(Block block, int meta) {
        if (block == Blocks.stone) return new Object[] { Blocks.stonebrick, Blocks.stone_brick_stairs, 0 };
        if (block == Blocks.cobblestone) return new Object[] { Blocks.stone, Blocks.stone_stairs, 3 };
        if (block == Blocks.stonebrick) return new Object[] { null, Blocks.stone_brick_stairs, 5 };
        if (block == Blocks.brick_block) return new Object[] { null, Blocks.brick_stairs, 4 };
        if (block == Blocks.sandstone) return new Object[] { null, Blocks.sandstone_stairs, 1 };
        if (block == Blocks.nether_brick) return new Object[] { null, Blocks.nether_brick_stairs, 6 };
        if (block == Blocks.quartz_block) return new Object[] { null, Blocks.quartz_stairs, 7 };
        return null;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hx,
        float hy, float hz) {
        if (!player.canPlayerEdit(x, y, z, side, stack)) return false;
        boolean hammer = false;
        for (ItemStack item : player.inventory.mainInventory) hammer |= TileAnvil.isHammer(item);
        if (!hammer) {
            if (!world.isRemote) player.addChatMessage(new ChatComponentTranslation("chisel.primordium.hammer"));
            return true;
        }
        if (world.isRemote) return true;
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        if (mode(stack) == 3) {
            if (!carve(world, x, y, z, block, meta, player, hx, hy, hz)) return true;
        } else {
            Object[] shapes = shapes(block, meta);
            if (shapes == null || shapes[mode(stack)] == null) return true;
            if (mode(stack) == 0) world.setBlock(x, y, z, (Block) shapes[0], 0, 3);
            else if (mode(stack) == 1) {
                int facing = MathHelper.floor_double(player.rotationYaw * 4F / 360F + 0.5) & 3;
                world.setBlock(
                    x,
                    y,
                    z,
                    (Block) shapes[1],
                    new int[] { 2, 1, 3, 0 }[facing] | (side == 0 || side > 1 && hy > 0.5F ? 0 : 4),
                    3);
            } else world.setBlock(
                x,
                y,
                z,
                Blocks.stone_slab,
                (Integer) shapes[2] | (side == 1 || side > 1 && hy > 0.5F ? 0 : 8),
                3);
        }
        world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "dig.stone", 1F, 1.5F);
        stack.damageItem(1, player);
        return true;
    }

    /** Takes out the first cube the player looks at */
    private static boolean carve(World world, int x, int y, int z, Block block, int meta, EntityPlayer player, float hx,
        float hy, float hz) {
        if (block != PBlocks.carved) {
            if (!block.renderAsNormalBlock() || !block.isOpaqueCube()
                || block.hasTileEntity(meta)
                || block.getBlockHardness(world, x, y, z) < 0) return false;
            world.setBlock(x, y, z, PBlocks.carved, 0, 3);
            ((TileCarved) world.getTileEntity(x, y, z)).block = block;
            ((TileCarved) world.getTileEntity(x, y, z)).meta = meta;
        }
        TileCarved tile = (TileCarved) world.getTileEntity(x, y, z);
        Vec3 look = player.getLookVec();
        for (float step = 0.01F; step < 1.8F; step += 0.03F) {
            int cx = MathHelper.floor_double((hx + look.xCoord * step) * 8);
            int cy = MathHelper.floor_double((hy + look.yCoord * step) * 8);
            int cz = MathHelper.floor_double((hz + look.zCoord * step) * 8);
            if (!tile.has(cx, cy, cz)) continue;
            tile.remove(cx, cy, cz);
            return true;
        }
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        super.addInformation(stack, player, list, advanced);
        list.add(StatCollector.translateToLocal("chisel.primordium." + MODES[mode(stack)]));
    }
}
