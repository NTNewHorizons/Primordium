package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.block.BlockCharcoal;
import com.ntnewhorizons.primordium.block.IIgnitable;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.recipe.Recipes;
import com.ntnewhorizons.primordium.tile.TileCampfire;

public class ItemFirestarter extends ItemPrim {

    private static final double REACH = 4.5;
    private final int chance;

    public ItemFirestarter(String name, int uses, int chance) {
        super(name);
        this.chance = chance;
        setMaxStackSize(1);
        setMaxDamage(uses);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 40;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.setItemInUse(stack, getMaxItemUseDuration(stack));
        return stack;
    }

    /** Torches and campfires have no collision box and the usual ray goes through them */
    private MovingObjectPosition getTarget(World world, EntityPlayer player) {
        double eye = player.posY + (world.isRemote ? 0 : player.getEyeHeight());
        Vec3 from = Vec3.createVectorHelper(player.posX, eye, player.posZ);
        Vec3 look = player.getLookVec();
        MovingObjectPosition hit = world.func_147447_a(
            from,
            from.addVector(look.xCoord * REACH, look.yCoord * REACH, look.zCoord * REACH),
            false,
            false,
            false);
        if (hit != null && world.getBlock(hit.blockX, hit.blockY, hit.blockZ) instanceof IIgnitable) return hit;
        return getMovingObjectPositionFromPlayer(world, player, false);
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int left) {
        MovingObjectPosition hit = getTarget(player.worldObj, player);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        if (player.worldObj.isRemote && left % 3 == 0) {
            player.worldObj
                .spawnParticle("smoke", hit.hitVec.xCoord, hit.hitVec.yCoord + 0.05, hit.hitVec.zCoord, 0, 0.05, 0);
        }
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        MovingObjectPosition hit = getTarget(world, player);
        if (world.isRemote || hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return stack;

        int x = hit.blockX;
        int y = hit.blockY;
        int z = hit.blockZ;
        stack.damageItem(1, player);

        Block block = world.getBlock(x, y, z);
        if (block instanceof IIgnitable) {
            BlockCharcoal.explain(world, x, y, z, player);
            if (world.rand.nextInt(100) < chance) ((IIgnitable) block).ignite(world, x, y, z);
            return stack;
        }
        if (hit.sideHit == 1 && world.isAirBlock(x, y + 1, z) && World.doesBlockHaveSolidTopSurface(world, x, y, z)) {
            tryCampfire(world, x, y + 1, z, chance);
        }
        return stack;
    }

    /** Three sticks and a log on the ground make a campfire, straw helps it catch */
    public static boolean tryCampfire(World world, int x, int y, int z, int chance) {
        int sticks = 0;
        int straw = 0;
        ItemStack log = null;
        List<EntityItem> items = world.getEntitiesWithinAABB(
            EntityItem.class,
            AxisAlignedBB.getBoundingBox(x - 0.5, y, z - 0.5, x + 1.5, y + 1, z + 1.5));
        for (EntityItem entity : items) {
            ItemStack stack = entity.getEntityItem();
            if (stack.getItem() == Items.stick) sticks += stack.stackSize;
            if (stack.getItem() == PItems.straw) straw += stack.stackSize;
            if (Recipes.isLog(stack)) log = stack;
        }
        if (sticks < 3 || log == null) return false;
        if (world.rand.nextInt(100) >= chance + Math.min(50, straw * 10) - (straw == 0 ? 10 : 0)) return false;
        world.setBlock(x, y, z, PBlocks.campfire, 0, 3);
        TileCampfire fire = (TileCampfire) world.getTileEntity(x, y, z);
        ItemStack one = log.copy();
        one.stackSize = 1;
        fire.addLog(one);
        take(items, Items.stick, 3);
        take(items, PItems.straw, 5);
        take(items, log.getItem(), 1);
        fire.light();
        return true;
    }

    private static void take(List<EntityItem> items, net.minecraft.item.Item item, int count) {
        for (EntityItem entity : items) {
            ItemStack stack = entity.getEntityItem();
            if (count <= 0 || stack.getItem() != item) continue;
            int used = Math.min(count, stack.stackSize);
            count -= used;
            stack.stackSize -= used;
            if (stack.stackSize <= 0) entity.setDead();
            else entity.setEntityItemStack(stack);
        }
    }

    public static boolean isFlint(ItemStack stack) {
        return stack != null && (stack.getItem() == Items.flint_and_steel
            || stack.getItem() == net.minecraft.item.Item.getItemFromBlock(Blocks.torch)
            || stack.getItem() == net.minecraft.item.Item.getItemFromBlock(PBlocks.torch));
    }
}
