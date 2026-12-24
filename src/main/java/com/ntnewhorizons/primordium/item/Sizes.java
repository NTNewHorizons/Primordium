package com.ntnewhorizons.primordium.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

/** How big a thing is decides which containers take it */
public enum Sizes {

    TINY,
    SMALL,
    NORMAL,
    LARGE,
    HUGE;

    public static Sizes of(ItemStack stack) {
        if (stack == null) return TINY;
        Item item = stack.getItem();
        if (item instanceof ItemBlock) {
            Block block = Block.getBlockFromItem(item);
            if (block instanceof BlockAnvil || block instanceof com.ntnewhorizons.primordium.block.BlockMachine)
                return HUGE;
            return block.renderAsNormalBlock() ? NORMAL : SMALL;
        }
        if (item instanceof ItemVessel || item instanceof ItemBag || item instanceof ItemDrinkware) return LARGE;
        if (item instanceof ItemArmor || item.getItemStackLimit(stack) == 1) return LARGE;
        return item instanceof ItemPart ? NORMAL : item.getItemStackLimit(stack) >= 64 ? SMALL : NORMAL;
    }

    public String getName() {
        return StatCollector.translateToLocal("size.primordium." + name().toLowerCase());
    }

    /** What is too big for a chest goes back to the player who has it open */
    public static void keepOut(net.minecraft.inventory.IInventory inv,
        net.minecraft.entity.player.EntityPlayer player) {
        if (!(inv instanceof net.minecraft.tileentity.TileEntityChest)) return;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack == null || of(stack) != HUGE) continue;
            inv.setInventorySlotContents(i, null);
            com.ntnewhorizons.primordium.tile.TileMachine.give(player, stack);
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("chat.primordium.too_big"));
        }
    }

    /** Two of these are as much as anyone can carry */
    public static boolean isHeavy(ItemStack stack) {
        return stack != null && Block.getBlockFromItem(stack.getItem()) instanceof BlockAnvil;
    }
}
