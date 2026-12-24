package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Scoop up gravel or sand, then wash it in water. The metadata counts the washes left. */
public class ItemPan extends ItemPrim {

    private static final int WASHES = 4;

    @SideOnly(Side.CLIENT)
    private IIcon full;

    public ItemPan() {
        super("pan");
        setMaxStackSize(1);
        setHasSubtypes(true);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 30;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hx,
        float hy, float hz) {
        Block block = world.getBlock(x, y, z);
        if (stack.getItemDamage() > 0 || block != Blocks.gravel && block != Blocks.sand) return false;
        if (!player.canPlayerEdit(x, y, z, side, stack)) return false;
        if (!world.isRemote) {
            world.func_147480_a(x, y, z, false);
            stack.setItemDamage(WASHES);
        }
        return true;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (stack.getItemDamage() > 0 && looksAtWater(world, player))
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
        return stack;
    }

    private boolean looksAtWater(World world, EntityPlayer player) {
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, true);
        return hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
            && world.getBlock(hit.blockX, hit.blockY, hit.blockZ)
                .getMaterial() == Material.water;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote || !looksAtWater(world, player)) return stack;
        stack.setItemDamage(stack.getItemDamage() - 1);
        world.playSoundAtEntity(player, "random.splash", 0.2F, 1.4F);
        ItemStack found = find(world.rand.nextInt(100));
        if (found != null && !player.inventory.addItemStackToInventory(found))
            player.dropPlayerItemWithRandomChoice(found, false);
        return stack;
    }

    /** Nickel is left out on purpose, it must only come from space */
    public static ItemStack find(int roll) {
        if (roll < 18) return PItems.smallOre.stack("copper", 1);
        if (roll < 26) return PItems.smallOre.stack("tin", 1);
        if (roll < 28) return PItems.smallOre.stack("gold", 1);
        if (roll < 31) return PItems.smallOre.stack("silver", 1);
        if (roll < 34) return PItems.smallOre.stack("zinc", 1);
        if (roll < 36) return PItems.smallOre.stack("lead", 1);
        if (roll < 50) return new ItemStack(PItems.rock);
        return null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(
            StatCollector
                .translateToLocal(stack.getItemDamage() > 0 ? "tip.primordium.pan_full" : "tip.primordium.pan_empty"));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        itemIcon = register.registerIcon(Primordium.MODID + ":pan");
        full = register.registerIcon(Primordium.MODID + ":pan_full");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return meta > 0 ? full : itemIcon;
    }
}
