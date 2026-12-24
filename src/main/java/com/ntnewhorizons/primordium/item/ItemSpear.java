package com.ntnewhorizons.primordium.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.entity.EntityThrownItem;

/** A sharpened pole. Stab, hold right click to throw, or sneak-click the ground to plant it. */
public class ItemSpear extends ItemSword {

    public ItemSpear() {
        super(Item.ToolMaterial.WOOD);
        setUnlocalizedName(Primordium.MODID + ".wooden_spear");
        setTextureName(Primordium.MODID + ":wooden_spear");
        setCreativeTab(Primordium.TAB);
        setMaxDamage(40);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hx,
        float hy, float hz) {
        if (!player.isSneaking() || side != 1
            || !player.canPlayerEdit(x, y + 1, z, side, stack)
            || !PBlocks.spear.canPlaceBlockAt(world, x, y + 1, z)) return false;
        if (!world.isRemote) {
            world.setBlock(x, y + 1, z, PBlocks.spear);
            stack.stackSize--;
        }
        return true;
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
                5 * power,
                0.4F + power,
                !player.capabilities.isCreativeMode));
        if (!player.capabilities.isCreativeMode) player.inventory.mainInventory[player.inventory.currentItem] = null;
    }
}
