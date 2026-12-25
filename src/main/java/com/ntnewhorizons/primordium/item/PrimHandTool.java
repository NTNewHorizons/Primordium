package com.ntnewhorizons.primordium.item;

import java.util.HashSet;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;

import com.ntnewhorizons.primordium.Primordium;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Knife, hammer and saw. They stay in the crafting grid and lose one use per craft. */
public class PrimHandTool extends ItemTool implements IPrimTool {

    private final ToolType type;
    private final PMaterial material;

    public PrimHandTool(ToolType type, PMaterial material, float damage) {
        super(damage, material.tool, new HashSet<Block>());
        this.type = type;
        this.material = material;
        String name = type.id() + "_" + material.id();
        setUnlocalizedName(Primordium.MODID + "." + name);
        setTextureName(Primordium.MODID + ":" + name);
        setCreativeTab(Primordium.TAB);
        if (type == ToolType.SAW) setHarvestLevel("axe", material.tool.getHarvestLevel());
    }

    @Override
    public ToolType getType() {
        return type;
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
    public float func_150893_a(ItemStack stack, Block block) {
        if (type == ToolType.KNIFE
            && (block == Blocks.web || block.getMaterial() == net.minecraft.block.material.Material.leaves)) return 8F;
        return super.func_150893_a(stack, block);
    }

    @Override
    public boolean hasContainerItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getContainerItem(ItemStack stack) {
        ItemStack used = stack.copy();
        used.stackSize = 1;
        used.setItemDamage(used.getItemDamage() + 1);
        return used;
    }

    @Override
    public boolean doesContainerItemLeaveCraftingGrid(ItemStack stack) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        Quality.addTooltip(stack, list);
    }
}
