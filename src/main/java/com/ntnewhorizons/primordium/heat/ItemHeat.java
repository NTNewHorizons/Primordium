package com.ntnewhorizons.primordium.heat;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.ntnewhorizons.primordium.Primordium;

/**
 * Temperature of an item in C. Only the last known value is stored, cooling is worked out from the time that passed.
 */
public class ItemHeat {

    private static final String TEMP = "primTemp";
    private static final String TIME = "primTime";
    private static final int COLD = 30;
    private static final float COOLING = 0.2F;

    public static float get(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound() || !stack.stackTagCompound.hasKey(TEMP)) return 0;
        long passed = Math.max(0, Primordium.proxy.getTime() - stack.stackTagCompound.getLong(TIME));
        float temp = stack.stackTagCompound.getFloat(TEMP) - passed * COOLING;
        return temp <= COLD ? 0 : temp;
    }

    public static void set(ItemStack stack, float temp) {
        if (temp <= COLD) {
            clear(stack);
            return;
        }
        if (!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
        stack.stackTagCompound.setFloat(TEMP, temp);
        stack.stackTagCompound.setLong(TIME, Primordium.proxy.getTime());
    }

    /** Moves the item towards the temperature of whatever heats it */
    public static float heat(ItemStack stack, float source, float rate) {
        float temp = get(stack);
        if (temp < source) temp = Math.min(source, Math.max(temp, COLD) + rate);
        set(stack, temp);
        return temp;
    }

    public static void clear(ItemStack stack) {
        if (!stack.hasTagCompound()) return;
        stack.stackTagCompound.removeTag(TEMP);
        stack.stackTagCompound.removeTag(TIME);
        if (stack.stackTagCompound.hasNoTags()) stack.stackTagCompound = null;
    }

    /** Into the water with it. False when it was cold already. */
    public static boolean quench(ItemStack stack, World world, double x, double y, double z) {
        if (get(stack) <= 0) return false;
        clear(stack);
        world.playSoundEffect(x, y, z, "random.fizz", 0.5F, 1.4F + world.rand.nextFloat() * 0.4F);
        if (world instanceof WorldServer)
            ((WorldServer) world).func_147487_a("explode", x, y + 0.3, z, 6, 0.1, 0.1, 0.1, 0.02);
        return true;
    }

    /** Cold items lose their heat tag, so they stack again */
    public static void clearIfCold(ItemStack stack) {
        if (stack != null && stack.hasTagCompound() && stack.stackTagCompound.hasKey(TEMP) && get(stack) == 0)
            clear(stack);
    }

    public static String describe(float temp) {
        String key;
        EnumChatFormatting color;
        if (temp < 210) {
            key = "warming";
            color = EnumChatFormatting.GRAY;
        } else if (temp < 480) {
            key = "hot";
            color = EnumChatFormatting.GRAY;
        } else if (temp < 730) {
            key = "darkred";
            color = EnumChatFormatting.DARK_RED;
        } else if (temp < 930) {
            key = "red";
            color = EnumChatFormatting.RED;
        } else if (temp < 1100) {
            key = "orange";
            color = EnumChatFormatting.GOLD;
        } else if (temp < 1300) {
            key = "yellow";
            color = EnumChatFormatting.YELLOW;
        } else {
            key = "white";
            color = EnumChatFormatting.WHITE;
        }
        return color + StatCollector
            .translateToLocal("heat.primordium." + key) + EnumChatFormatting.GRAY + " (" + (int) temp + " C)";
    }
}
