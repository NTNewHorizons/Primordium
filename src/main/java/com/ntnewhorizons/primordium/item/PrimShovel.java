package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.Primordium;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class PrimShovel extends ItemSpade implements IPrimTool {

    private final PMaterial material;

    public PrimShovel(PMaterial material) {
        super(material.tool);
        this.material = material;
        String name = "shovel_" + material.id();
        setUnlocalizedName(Primordium.MODID + "." + name);
        setTextureName(Primordium.MODID + ":" + name);
        setCreativeTab(Primordium.TAB);
    }

    @Override
    public ToolType getType() {
        return ToolType.SHOVEL;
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
    public float getDigSpeed(ItemStack stack, Block block, int meta) {
        return super.getDigSpeed(stack, block, meta) * Quality.bonus(stack, 0.2F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        Quality.addTooltip(stack, list);
    }
}
