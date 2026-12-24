package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/** How well an item was forged: 0 is cast or knapped, 4 is perfect */
public class Quality {

    private static final String TAG = "primQuality";

    public static int get(ItemStack stack) {
        return stack.hasTagCompound() ? stack.stackTagCompound.getByte(TAG) : 0;
    }

    public static void set(ItemStack stack, int quality) {
        if (quality <= 0) return;
        if (!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
        stack.stackTagCompound.setByte(TAG, (byte) quality);
    }

    public static float bonus(ItemStack stack, float perfect) {
        return 1F + get(stack) / 4F * perfect;
    }

    public static void addTooltip(ItemStack stack, List<String> list) {
        int quality = get(stack);
        if (quality > 0)
            list.add(EnumChatFormatting.GOLD + StatCollector.translateToLocal("quality.primordium." + quality));
    }
}
