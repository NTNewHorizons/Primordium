package com.ntnewhorizons.primordium.food;

import java.util.List;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.item.PItems;

/** Food remembers the day it was made. Preserving stretches how long it lasts, the kinds multiply. */
public class FoodRot {

    private static final String DAY = "primDay";
    private static final String KEPT = "primKept";
    private static final int DAY_TICKS = 24000;

    public enum Kept {

        SALTED(2),
        SMOKED(2),
        DRIED(2),
        BRINED(1.5F),
        PICKLED(3),
        JARRED(100);

        final float longer;

        Kept(float longer) {
            this.longer = longer;
        }
    }

    public static boolean rots(ItemStack stack) {
        if (!Config.foodRots || stack == null || !(stack.getItem() instanceof ItemFood)) return false;
        if (stack.getItem() == PItems.food) return PItems.food.life(stack) > 0;
        String name = net.minecraft.item.Item.itemRegistry.getNameForObject(stack.getItem());
        return name != null && !name.contains("golden_apple") && !name.contains("rotten") && !name.startsWith("hbm:");
    }

    private static int today() {
        return (int) (Primordium.proxy.getTime() / DAY_TICKS);
    }

    public static float life(ItemStack stack) {
        float days = stack.getItem() == PItems.food ? PItems.food.life(stack) : Config.foodDays;
        int kept = kept(stack);
        for (Kept kind : Kept.values()) if ((kept & 1 << kind.ordinal()) != 0) days *= kind.longer;
        return days;
    }

    private static int kept(ItemStack stack) {
        return stack.hasTagCompound() ? stack.stackTagCompound.getByte(KEPT) : 0;
    }

    public static boolean has(ItemStack stack, Kept kind) {
        return (kept(stack) & 1 << kind.ordinal()) != 0;
    }

    public static void keep(ItemStack stack, Kept kind) {
        stamp(stack);
        stack.stackTagCompound.setByte(KEPT, (byte) (kept(stack) | 1 << kind.ordinal()));
    }

    private static void stamp(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
        if (!stack.stackTagCompound.hasKey(DAY)) stack.stackTagCompound.setInteger(DAY, today());
    }

    public static boolean isRotten(ItemStack stack) {
        return stack.hasTagCompound() && stack.stackTagCompound.hasKey(DAY)
            && today() - stack.stackTagCompound.getInteger(DAY) > life(stack);
    }

    /** Dates new food, turns old food into a rotten mess and joins stacks that differ by date only */
    public static void update(IInventory inv) {
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!rots(stack)) continue;
            stamp(stack);
            if (isRotten(stack)) {
                inv.setInventorySlotContents(i, PItems.food.stack("rotten_food", stack.stackSize));
                continue;
            }
            for (int j = 0; j < i; j++) {
                ItemStack other = inv.getStackInSlot(j);
                if (other == null || !other.isItemEqual(stack)
                    || !other.hasTagCompound()
                    || kept(other) != kept(stack)
                    || other.stackSize >= other.getMaxStackSize()) continue;
                if (!sameButDate(other, stack)) continue;
                int moved = Math.min(stack.stackSize, other.getMaxStackSize() - other.stackSize);
                other.stackTagCompound.setInteger(
                    DAY,
                    Math.min(other.stackTagCompound.getInteger(DAY), stack.stackTagCompound.getInteger(DAY)));
                other.stackSize += moved;
                stack.stackSize -= moved;
                if (stack.stackSize <= 0) {
                    inv.setInventorySlotContents(i, null);
                    break;
                }
            }
        }
    }

    /** Food in an open chest calls silverfish now and then, they eat one of it */
    public static void attractPests(IInventory inv, net.minecraft.entity.player.EntityPlayer player) {
        if (!Config.pests || !(inv instanceof net.minecraft.tileentity.TileEntityChest)
            || player.worldObj.rand.nextInt(60) != 0) return;
        net.minecraft.tileentity.TileEntityChest chest = (net.minecraft.tileentity.TileEntityChest) inv;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!rots(stack) || kept(stack) != 0) continue;
            inv.decrStackSize(i, 1);
            net.minecraft.entity.monster.EntitySilverfish pest = new net.minecraft.entity.monster.EntitySilverfish(
                player.worldObj);
            pest.setPosition(chest.xCoord + 0.5, chest.yCoord + 1, chest.zCoord + 0.5);
            player.worldObj.spawnEntityInWorld(pest);
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("chat.primordium.pests"));
            return;
        }
    }

    private static boolean sameButDate(ItemStack a, ItemStack b) {
        NBTTagCompound left = (NBTTagCompound) a.stackTagCompound.copy();
        NBTTagCompound right = (NBTTagCompound) b.stackTagCompound.copy();
        left.removeTag(DAY);
        right.removeTag(DAY);
        return left.equals(right);
    }

    /** A sealed container keeps its food as it was, call it once a day */
    public static void pause(IInventory inv, int days) {
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (rots(stack) && stack.hasTagCompound() && stack.stackTagCompound.hasKey(DAY))
                stack.stackTagCompound.setInteger(DAY, stack.stackTagCompound.getInteger(DAY) + days);
        }
    }

    public static void addTooltip(ItemStack stack, List<String> list) {
        if (!rots(stack)) return;
        for (Kept kind : Kept.values()) if (has(stack, kind)) list.add(
            EnumChatFormatting.AQUA + StatCollector.translateToLocal(
                "kept.primordium." + kind.name()
                    .toLowerCase()));
        if (has(stack, Kept.JARRED)) return;
        int age = stack.hasTagCompound() && stack.stackTagCompound.hasKey(DAY)
            ? today() - stack.stackTagCompound.getInteger(DAY)
            : 0;
        list.add(
            EnumChatFormatting.GRAY + StatCollector
                .translateToLocalFormatted("tip.primordium.rots", Math.max(0, (int) life(stack) - age + 1)));
    }
}
