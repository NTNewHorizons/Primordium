package com.ntnewhorizons.primordium.item;

import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraftforge.common.util.EnumHelper;

import com.ntnewhorizons.primordium.heat.Metal;

public enum PMaterial {

    STONE(null, 0x9A9A9A, 0, 60, 3.5F, 0.5F, 5),
    COPPER(Metal.COPPER, 1, 160, 4.75F, 1.5F, 10),
    BRONZE(Metal.BRONZE, 2, 225, 5.75F, 2F, 12),
    BLACK_BRONZE(Metal.BLACK_BRONZE, 2, 270, 6F, 2.25F, 14),
    IRON(Metal.IRON, 2, 400, 6.5F, 2.5F, 14),
    STEEL(Metal.STEEL, 3, 750, 8F, 3F, 12),
    BLACK_STEEL(Metal.BLACK_STEEL, 3, 1200, 9.5F, 3.5F, 14),
    RED_STEEL(Metal.RED_STEEL, 4, 2000, 11F, 4F, 16),
    BLUE_STEEL(Metal.BLUE_STEEL, 4, 2000, 11F, 4F, 16);

    public final Metal metal;
    public final int color;
    public final ToolMaterial tool;

    PMaterial(Metal metal, int level, int uses, float speed, float damage, int enchant) {
        this(metal, metal.color, level, uses, speed, damage, enchant);
    }

    PMaterial(Metal metal, int color, int level, int uses, float speed, float damage, int enchant) {
        this.metal = metal;
        this.color = color;
        this.tool = EnumHelper.addToolMaterial("PRIMORDIUM_" + name(), level, uses, speed, damage, enchant);
    }

    public String id() {
        return name().toLowerCase();
    }

    public ArmorMaterial armorMaterial() {
        int level = ordinal();
        int[] points = level <= 1 ? new int[] { 1, 4, 3, 1 }
            : level <= 3 ? new int[] { 2, 5, 4, 1 }
                : level <= 5 ? new int[] { 2, 6, 5, 2 }
                    : level == 6 ? new int[] { 3, 7, 6, 3 } : new int[] { 3, 8, 6, 3 };
        return EnumHelper.addArmorMaterial("PRIMORDIUM_" + name(), 6 + level * 5, points, tool.getEnchantability());
    }

    public boolean has(ToolType type) {
        return this == STONE ? type.stone : type.metal;
    }

    public static PMaterial of(Metal metal) {
        for (PMaterial material : values()) if (material.metal == metal) return material;
        return null;
    }
}
