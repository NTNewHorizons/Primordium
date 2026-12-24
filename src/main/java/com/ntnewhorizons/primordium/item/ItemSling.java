package com.ntnewhorizons.primordium.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.entity.EntityThrownItem;

/** Throws loose rocks */
public class ItemSling extends ItemPrim {

    public ItemSling() {
        super("sling");
        setMaxStackSize(1);
        setMaxDamage(128);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.capabilities.isCreativeMode || player.inventory.hasItem(PItems.rock))
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
        return stack;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int left) {
        float power = Math.min(1F, (getMaxItemUseDuration(stack) - left) / 20F);
        if (power < 0.2F || !player.capabilities.isCreativeMode && !player.inventory.consumeInventoryItem(PItems.rock))
            return;
        world.playSoundAtEntity(player, "random.bow", 0.6F, 0.7F);
        stack.damageItem(1, player);
        if (!world.isRemote) world.spawnEntityInWorld(
            new EntityThrownItem(world, player, new ItemStack(PItems.rock), 1 + 4 * power, 0.4F + power, false));
    }
}
