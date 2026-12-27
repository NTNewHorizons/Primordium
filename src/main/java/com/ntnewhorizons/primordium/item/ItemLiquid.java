package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.ntnewhorizons.primordium.food.Liquid;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Stands for a barrel's liquid in NEI. Metadata is the liquid. */
public class ItemLiquid extends ItemPrim {

    public ItemLiquid() {
        super("liquid");
        setHasSubtypes(true);
        setCreativeTab(null);
    }

    public static ItemStack stack(Liquid liquid) {
        return new ItemStack(PItems.liquid, 1, liquid.ordinal());
    }

    private static Liquid liquid(int meta) {
        Liquid liquid = Liquid.of(meta);
        return liquid == null ? Liquid.WATER : liquid;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return liquid(stack.getItemDamage()).getName();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        list.add(stack(Liquid.LIMEWATER));
        list.add(stack(Liquid.TANNIN));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getSpriteNumber() {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {}

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return liquid(meta).getIcon();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return liquid(stack.getItemDamage()).getTint();
    }
}
