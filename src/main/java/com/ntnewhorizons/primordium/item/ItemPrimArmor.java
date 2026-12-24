package com.ntnewhorizons.primordium.item;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.ntnewhorizons.primordium.Primordium;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Metal armor and clothes, vanilla's iron or leather look in another colour */
public class ItemPrimArmor extends ItemArmor {

    public static final String[] PIECES = { "helmet", "chestplate", "leggings", "boots" };
    private final int color;
    private final String icon;
    private final String layer;
    private final boolean cloth;

    public ItemPrimArmor(ArmorMaterial material, int piece, String name, int color, boolean cloth) {
        super(material, 0, piece);
        this.color = color;
        this.icon = name;
        this.layer = Primordium.MODID + ":textures/models/armor/"
            + (cloth ? name : name.substring(PIECES[piece].length() + 1) + "_" + (piece == 2 ? 2 : 1))
            + ".png";
        this.cloth = cloth;
        setUnlocalizedName(Primordium.MODID + "." + name);
        setCreativeTab(Primordium.TAB);
    }

    @Override
    public int getColor(ItemStack stack) {
        if (!cloth) return -1;
        return stack.hasTagCompound() && stack.stackTagCompound.hasKey("color")
            ? stack.stackTagCompound.getInteger("color")
            : color;
    }

    @Override
    public boolean hasColor(ItemStack stack) {
        return cloth;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return type == null ? layer : Primordium.MODID + ":textures/blocks/placed.png";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public net.minecraft.client.model.ModelBiped getArmorModel(net.minecraft.entity.EntityLivingBase wearer,
        ItemStack stack, int slot) {
        return cloth
            ? com.ntnewhorizons.primordium.player.ModelClothes
                .get(icon.substring(0, icon.indexOf('_')), armorType, wearer)
            : null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return cloth ? getColor(stack) : 0xFFFFFF;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        itemIcon = register.registerIcon(Primordium.MODID + ":" + icon);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int meta, int pass) {
        return itemIcon;
    }
}
