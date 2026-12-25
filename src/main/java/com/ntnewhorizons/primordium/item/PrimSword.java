package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

import com.ntnewhorizons.primordium.Primordium;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class PrimSword extends ItemSword implements IPrimTool {

    private final PMaterial material;

    public PrimSword(PMaterial material) {
        super(material.tool);
        this.material = material;
        String name = "sword_" + material.id();
        setUnlocalizedName(Primordium.MODID + "." + name);
        setTextureName(Primordium.MODID + ":" + name);
        setCreativeTab(Primordium.TAB);
    }

    @Override
    public ToolType getType() {
        return ToolType.SWORD;
    }

    @Override
    public PMaterial getMaterial() {
        return material;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return (int) (super.getMaxDamage(stack) * Quality.bonus(stack, 0.5F));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        Quality.addTooltip(stack, list);
    }
}
