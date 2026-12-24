package com.ntnewhorizons.primordium.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.entity.EntityThrownItem;

/** Stab with it or hold right click and throw */
public class ItemJavelin extends PrimHandTool {

    private final float damage;

    public ItemJavelin(PMaterial material) {
        super(ToolType.JAVELIN, material, 3F);
        damage = 5 + material.tool.getDamageVsEntity() * 1.5F;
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
        player.setItemInUse(stack, getMaxItemUseDuration(stack));
        return stack;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int left) {
        float power = Math.min(1F, (getMaxItemUseDuration(stack) - left) / 20F);
        if (power < 0.3F) return;
        world.playSoundAtEntity(player, "random.bow", 0.6F, 0.6F);
        if (!world.isRemote) world.spawnEntityInWorld(
            new EntityThrownItem(
                world,
                player,
                stack.copy(),
                damage * power,
                0.5F + power,
                !player.capabilities.isCreativeMode));
        if (!player.capabilities.isCreativeMode) player.inventory.mainInventory[player.inventory.currentItem] = null;
    }
}
