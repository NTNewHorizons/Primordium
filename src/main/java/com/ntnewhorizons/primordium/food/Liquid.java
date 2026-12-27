package com.ntnewhorizons.primordium.food;

import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Everything a barrel or a jug can hold. */
public enum Liquid {

    WATER(0x3F60E0),
    SALT_WATER(0x4F80C0),
    LIMEWATER(0xD8E0D8),
    TANNIN(0x6A4020);

    public final int color;

    Liquid(int color) {
        this.color = color;
    }

    public String getName() {
        return StatCollector.translateToLocal("liquid.primordium." + name().toLowerCase());
    }

    private boolean isWater() {
        return this == WATER || this == SALT_WATER;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIcon() {
        return (isWater() ? Blocks.water : Blocks.snow).getIcon(1, 0);
    }

    @SideOnly(Side.CLIENT)
    public int getTint() {
        return isWater() ? Blocks.water.getBlockColor() : color;
    }

    public static Liquid of(int id) {
        return id >= 0 && id < values().length ? values()[id] : null;
    }
}
