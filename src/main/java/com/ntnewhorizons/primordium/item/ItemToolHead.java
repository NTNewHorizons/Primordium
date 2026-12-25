package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.compat.Tinkers;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Metadata is the material */
public class ItemToolHead extends ItemPrim {

    public final ToolType type;

    public ItemToolHead(ToolType type) {
        super("head_" + type.id());
        this.type = type;
        setHasSubtypes(true);
        setMaxStackSize(16);
    }

    public static PMaterial material(ItemStack stack) {
        int meta = stack.getItemDamage();
        return PMaterial.values()[meta >= 0 && meta < PMaterial.values().length ? meta : 0];
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return StatCollector.translateToLocalFormatted(
            "head.primordium." + type.id(),
            StatCollector.translateToLocal("material.primordium." + material(stack).id()));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (PMaterial material : PMaterial.values())
            if (material.has(type)) list.add(new ItemStack(item, 1, material.ordinal()));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        Quality.addTooltip(stack, list);
        if (Tinkers.getPart(stack) == null) return;
        list.add(StatCollector.translateToLocal("tip.primordium.tinkers"));
        if (Quality.get(stack) > 0) list.add(StatCollector.translateToLocal("tip.primordium.tinkers.quality"));
    }

    @SideOnly(Side.CLIENT)
    private net.minecraft.util.IIcon[] icons;

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        icons = new net.minecraft.util.IIcon[PMaterial.values().length];
        for (PMaterial material : PMaterial.values()) if (material.has(type)) icons[material.ordinal()] = register
            .registerIcon(Primordium.MODID + ":head_" + type.id() + "_" + material.id());
        itemIcon = icons[PMaterial.COPPER.ordinal()];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public net.minecraft.util.IIcon getIconFromDamage(int meta) {
        return meta >= 0 && meta < icons.length && icons[meta] != null ? icons[meta] : itemIcon;
    }
}
