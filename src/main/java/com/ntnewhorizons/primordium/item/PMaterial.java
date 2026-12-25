package com.ntnewhorizons.primordium.item;

import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraftforge.common.util.EnumHelper;

import com.ntnewhorizons.primordium.heat.Metal;

/** Starter tools, Tinkers' and NTM's of the same metal have to be better */
public enum PMaterial {

    STONE(null, 0x9A9A9A, 0, 60, 3.5F, 0.5F, 5),
    COPPER(Metal.COPPER, 1, 160, 4.75F, 1.5F, 10),
    BRONZE(Metal.BRONZE, 2, 225, 5.75F, 1.75F, 12),
    IRON(Metal.IRON, 2, 250, 6F, 2F, 14),
    STEEL(Metal.STEEL, 3, 500, 6.5F, 2F, 12);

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
        int[] points = this == COPPER ? new int[] { 1, 4, 3, 1 }
            : this == BRONZE ? new int[] { 2, 5, 4, 1 } : new int[] { 2, 6, 5, 2 };
        int durability = this == COPPER ? 11 : this == BRONZE ? 16 : 31;
        return EnumHelper.addArmorMaterial("PRIMORDIUM_" + name(), durability, points, tool.getEnchantability());
    }

    public boolean has(ToolType type) {
        return this == STONE ? type.stone : type.metal;
    }

    public static PMaterial of(Metal metal) {
        for (PMaterial material : values()) if (material.metal == metal) return material;
        return null;
    }
}
