package com.ntnewhorizons.primordium.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Cuts plants and leaves in a 3x3x3 cube */
public class ItemScythe extends PrimHandTool {

    private boolean cutting;

    public ItemScythe(PMaterial material) {
        super(ToolType.SCYTHE, material, 2F);
    }

    private static boolean isPlant(Block block) {
        Material material = block.getMaterial();
        return material == Material.plants || material == Material.vine || material == Material.leaves;
    }

    @Override
    public float func_150893_a(ItemStack stack, Block block) {
        return isPlant(block) ? 10F : super.func_150893_a(stack, block);
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z,
        EntityLivingBase entity) {
        if (cutting || world.isRemote || !isPlant(block) || !(entity instanceof EntityPlayerMP))
            return super.onBlockDestroyed(stack, world, block, x, y, z, entity);
        cutting = true;
        try {
            for (int i = 0; i < 27 && stack.stackSize > 0; i++) {
                int bx = x + i % 3 - 1;
                int by = y + i / 9 - 1;
                int bz = z + i / 3 % 3 - 1;
                if (i != 13 && isPlant(world.getBlock(bx, by, bz)))
                    ((EntityPlayerMP) entity).theItemInWorldManager.tryHarvestBlock(bx, by, bz);
            }
        } finally {
            cutting = false;
        }
        stack.damageItem(1, entity);
        return true;
    }
}
