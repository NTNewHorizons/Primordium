package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.ntnewhorizons.primordium.heat.Metal;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Half-finished metal: sheets and double ingots. Metadata is the metal. */
public class ItemPart extends ItemPrim {

    public enum Kind {

        DOUBLE_INGOT("ingotDouble", 200),
        SHEET("sheet", 200),
        DOUBLE_SHEET("sheetDouble", 400);

        public final String dict;
        public final int units;

        Kind(String dict, int units) {
            this.dict = dict;
            this.units = units;
        }

        public String id() {
            return name().toLowerCase();
        }
    }

    public final Kind kind;
    @SideOnly(Side.CLIENT)
    private net.minecraft.util.IIcon[] icons;

    public ItemPart(Kind kind) {
        super(kind.id());
        this.kind = kind;
        setHasSubtypes(true);
        setMaxStackSize(16);
    }

    public static Metal metal(ItemStack stack) {
        int meta = stack.getItemDamage();
        return Metal.values()[meta >= 0 && meta < Metal.values().length ? meta : 0];
    }

    /** Only what tools, armor and anvils are made of is worked into parts */
    public static boolean exists(Metal metal) {
        return metal == Metal.COPPER || metal == Metal.BRONZE || metal == Metal.IRON || metal == Metal.STEEL;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return StatCollector.translateToLocalFormatted("part.primordium." + kind.id(), metal(stack).getName());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister register) {
        icons = new net.minecraft.util.IIcon[Metal.values().length];
        for (Metal metal : Metal.values()) if (exists(metal))
            icons[metal.ordinal()] = register.registerIcon("primordium:" + kind.id() + "_" + metal.id());
        itemIcon = icons[Metal.COPPER.ordinal()];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public net.minecraft.util.IIcon getIconFromDamage(int meta) {
        return meta >= 0 && meta < icons.length && icons[meta] != null ? icons[meta] : itemIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (Metal metal : Metal.values()) if (exists(metal)) list.add(new ItemStack(item, 1, metal.ordinal()));
    }
}
