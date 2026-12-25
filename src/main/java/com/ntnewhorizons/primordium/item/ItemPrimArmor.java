package com.ntnewhorizons.primordium.item;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.Primordium;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemPrimArmor extends ItemArmor {

    public static final String[] PIECES = { "helmet", "chestplate", "leggings", "boots" };
    private final String icon;
    private final String layer;

    public ItemPrimArmor(ArmorMaterial armor, int piece, PMaterial material) {
        super(armor, 0, piece);
        icon = PIECES[piece] + "_" + material.id();
        layer = Primordium.MODID + ":textures/models/armor/" + material.id() + "_" + (piece == 2 ? 2 : 1) + ".png";
        setUnlocalizedName(Primordium.MODID + "." + icon);
        setCreativeTab(Primordium.TAB);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return layer;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        itemIcon = register.registerIcon(Primordium.MODID + ":" + icon);
    }
}
