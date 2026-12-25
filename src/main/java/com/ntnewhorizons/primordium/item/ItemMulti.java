package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.recipe.Recipes;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** One item per metadata value, each with its own name and texture */
public class ItemMulti extends ItemPrim {

    protected final String prefix;
    protected final String[] names;

    @SideOnly(Side.CLIENT)
    protected IIcon[] icons;

    public ItemMulti(String prefix, String... names) {
        super(prefix);
        this.prefix = prefix;
        this.names = names;
        setHasSubtypes(true);
    }

    public ItemStack stack(String name, int count) {
        for (int i = 0; i < names.length; i++) if (names[i].equals(name)) return new ItemStack(this, count, i);
        throw new IllegalArgumentException(name);
    }

    public String name(ItemStack stack) {
        return names[index(stack)];
    }

    protected int index(ItemStack stack) {
        return stack.getItemDamage() < names.length ? stack.getItemDamage() : 0;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return super.getUnlocalizedName() + "." + names[index(stack)];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < names.length; i++) {
            ItemStack stack = new ItemStack(item, 1, i);
            if (!Recipes.isStandIn(stack)) list.add(stack);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        icons = new IIcon[names.length];
        for (int i = 0; i < names.length; i++)
            icons[i] = register.registerIcon(Primordium.MODID + ":" + prefix + "_" + names[i]);
        itemIcon = icons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return icons[meta < icons.length ? meta : 0];
    }
}
