package com.ntnewhorizons.primordium.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Hold right click to stop most of a hit */
public class ItemShield extends ItemPrim {

    public final PMaterial material;

    public ItemShield(PMaterial material) {
        super("shield_" + material.id());
        this.material = material;
        setTextureName("primordium:double_sheet_" + material.id());
        setMaxStackSize(1);
        setMaxDamage(material.tool.getMaxUses());
        setFull3D();
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.block;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.setItemInUse(stack, getMaxItemUseDuration(stack));
        return stack;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return 0xFFFFFF;
    }
}
