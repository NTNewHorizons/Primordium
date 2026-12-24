package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.ntnewhorizons.primordium.heat.Metal;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Half-finished metal: sheets, rods, double ingots. Metadata is the metal, one grey texture gets tinted. */
public class ItemPart extends ItemPrim {

    public enum Kind {

        DOUBLE_INGOT("ingotDouble", 200),
        SHEET("sheet", 200),
        DOUBLE_SHEET("sheetDouble", 400),
        ROD("rod", 50),
        LAMP_FRAME(null, 100);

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
        setMaxStackSize(kind == Kind.ROD ? 64 : 16);
    }

    public static Metal metal(ItemStack stack) {
        int meta = stack.getItemDamage();
        return Metal.values()[meta >= 0 && meta < Metal.values().length ? meta : 0];
    }

    /** Nickel is only an ingredient, so it has no parts and nothing here can stand in for it */
    public static boolean exists(Metal metal) {
        return metal != Metal.NICKEL && metal != Metal.PIG_IRON;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return StatCollector.translateToLocalFormatted("part.primordium." + kind.id(), metal(stack).getName());
    }

    /** TerraFirmaCraft has no rods or lamp frames, these take a plain picture in the metal's colour */
    private boolean isTinted() {
        return kind == Kind.ROD || kind == Kind.LAMP_FRAME;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister register) {
        icons = new net.minecraft.util.IIcon[Metal.values().length];
        for (Metal metal : Metal.values()) if (exists(metal)) icons[metal.ordinal()] = register.registerIcon(
            isTinted() ? kind == Kind.ROD ? "stick" : "flower_pot" : "primordium:" + kind.id() + "_" + metal.id());
        itemIcon = icons[0];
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

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return isTinted() ? metal(stack).color : 0xFFFFFF;
    }
}
