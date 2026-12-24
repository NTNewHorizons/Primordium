package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Red steel carries four buckets of water, blue steel four of lava. Metadata is how much is in it. */
public class ItemSteelBucket extends ItemPrim {

    private static final int MAX = 4;
    private final Block still;
    private final Block flowing;

    public ItemSteelBucket(String name, Block still, Block flowing) {
        super(name);
        this.still = still;
        this.flowing = flowing;
        setMaxStackSize(1);
        setHasSubtypes(true);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, !player.isSneaking());
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK
            || !world.canMineBlock(player, hit.blockX, hit.blockY, hit.blockZ)) return stack;
        Block block = world.getBlock(hit.blockX, hit.blockY, hit.blockZ);
        if (block == still && world.getBlockMetadata(hit.blockX, hit.blockY, hit.blockZ) == 0
            && stack.getItemDamage() < MAX) {
            if (!world.isRemote) {
                world.setBlockToAir(hit.blockX, hit.blockY, hit.blockZ);
                stack.setItemDamage(stack.getItemDamage() + 1);
            }
            return stack;
        }
        if (stack.getItemDamage() == 0) return stack;
        ForgeDirection dir = ForgeDirection.getOrientation(hit.sideHit);
        boolean inside = block.isReplaceable(world, hit.blockX, hit.blockY, hit.blockZ);
        int x = hit.blockX + (inside ? 0 : dir.offsetX);
        int y = hit.blockY + (inside ? 0 : dir.offsetY);
        int z = hit.blockZ + (inside ? 0 : dir.offsetZ);
        if (!player.canPlayerEdit(x, y, z, hit.sideHit, stack) || !world.isAirBlock(x, y, z) && !world.getBlock(x, y, z)
            .isReplaceable(world, x, y, z)) return stack;
        if (still == Blocks.water && world.provider.isHellWorld) return stack;
        if (!world.isRemote) {
            world.setBlock(x, y, z, flowing, 0, 3);
            stack.setItemDamage(stack.getItemDamage() - 1);
        }
        return stack;
    }

    @SideOnly(Side.CLIENT)
    private net.minecraft.util.IIcon full;

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister register) {
        super.registerIcons(register);
        full = register.registerIcon(getIconString() + "_full");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public net.minecraft.util.IIcon getIconFromDamage(int meta) {
        return meta > 0 ? full : itemIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(
            StatCollector.translateToLocalFormatted(
                "tip.primordium.bucket",
                still.getLocalizedName(),
                stack.getItemDamage(),
                MAX));
    }
}
