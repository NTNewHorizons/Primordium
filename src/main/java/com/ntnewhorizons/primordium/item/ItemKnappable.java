package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.gui.GuiHandler;
import com.ntnewhorizons.primordium.recipe.Knapping;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemKnappable extends ItemPrim {

    public ItemKnappable(String name) {
        super(name);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        openKnapping(stack, world, player);
        return stack;
    }

    public static boolean openKnapping(ItemStack stack, World world, EntityPlayer player) {
        Knapping.Material material = Knapping.materialOf(stack);
        if (material == null || stack.stackSize < material.needed) return false;
        if (!world.isRemote) player.openGui(Primordium.instance, GuiHandler.KNAPPING, world, material.ordinal(), 0, 0);
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(StatCollector.translateToLocal("tip.primordium.knap"));
    }
}
