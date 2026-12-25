package com.ntnewhorizons.primordium.compat;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.item.ItemToolHead;
import com.ntnewhorizons.primordium.item.PMaterial;
import com.ntnewhorizons.primordium.item.ToolType;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import tconstruct.library.event.ToolBuildEvent;

/** Copper and iron heads work in the Tool Station. Bronze and steel ones would skip the smeltery. */
public class Tinkers {

    private static final int IRON = 2;
    private static final int COPPER = 13;

    /** The Tinkers' part this head stands for, or null */
    public static ItemStack getPart(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemToolHead)) return null;
        PMaterial material = ItemToolHead.material(stack);
        if (material != PMaterial.COPPER && material != PMaterial.IRON) return null;
        String name = getName(((ItemToolHead) stack.getItem()).type);
        Item part = name == null ? null : GameRegistry.findItem("TConstruct", name);
        return part == null ? null : new ItemStack(part, 1, material == PMaterial.COPPER ? COPPER : IRON);
    }

    private static String getName(ToolType type) {
        switch (type) {
            case PICKAXE:
                return "pickaxeHead";
            case AXE:
                return "hatchetHead";
            case SHOVEL:
                return "shovelHead";
            case SWORD:
                return "swordBlade";
            default:
                return null;
        }
    }

    private static ItemStack swap(ItemStack stack) {
        ItemStack part = getPart(stack);
        return part == null ? stack : part;
    }

    /** Only registered with Tinkers' installed */
    public static class Handler {

        @SubscribeEvent
        public void onBuild(ToolBuildEvent event) {
            event.headStack = swap(event.headStack);
            event.accessoryStack = swap(event.accessoryStack);
        }
    }
}
