package com.ntnewhorizons.primordium.farm;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.recipe.Recipes;
import com.ntnewhorizons.primordium.tile.TileHive;

public class Farming {

    /** N, P, K per item, or null when it is no fertilizer */
    private static int[] getFertilizer(ItemStack stack) {
        if (stack.getItem() == Items.dye && stack.getItemDamage() == 15) return new int[] { 0, 30, 0 };
        if (stack.getItem() == PItems.material.get("potash") || Recipes.isOre(stack, "dustPotassium"))
            return new int[] { 0, 0, 40 };
        if (stack.getItem() == PItems.material.get("wood_ash")) return new int[] { 0, 5, 15 };
        if (stack.getItem() == PItems.material.get("compost")) return new int[] { 15, 15, 15 };
        if (stack.getItem() == PItems.material.get("lime")) return new int[] { 5, 10, 0 };
        if (Recipes.isOre(stack, "dustSaltpeter")) return new int[] { 40, 0, 10 };
        if (Recipes.isOre(stack, "dustPhosphorus")) return new int[] { 0, 50, 0 };
        return null;
    }

    public static boolean fertilize(World world, int x, int y, int z, ItemStack stack, EntityPlayer player) {
        int[] npk = getFertilizer(stack);
        if (npk == null || world.getBlock(x, y, z) != Blocks.farmland) return false;
        if (!world.isRemote) {
            Soil.change(world, x, y, z, npk[0], npk[1], npk[2]);
            if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0)
                player.inventory.mainInventory[player.inventory.currentItem] = null;
            world.playAuxSFX(2005, x, y + 1, z, 0);
        }
        return true;
    }

    /**
     * N, P, K and growth of the field a player with a hoe looks at, growth -1 without a crop, all -1 without a field
     */
    public static byte[] look(EntityPlayer player) {
        byte[] out = { -1, -1, -1, -1 };
        if (player.getHeldItem() == null || !(player.getHeldItem()
            .getItem() instanceof ItemHoe)) return out;
        World world = player.worldObj;
        Vec3 eye = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 look = player.getLookVec();
        MovingObjectPosition hit = world
            .rayTraceBlocks(eye, eye.addVector(look.xCoord * 5, look.yCoord * 5, look.zCoord * 5));
        if (hit == null) return out;
        int y = hit.blockY;
        Block block = world.getBlock(hit.blockX, y, hit.blockZ);
        if (block != Blocks.farmland) {
            y--;
            if (world.getBlock(hit.blockX, y, hit.blockZ) != Blocks.farmland) return out;
            if (block instanceof BlockCrop)
                out[3] = (byte) (world.getBlockMetadata(hit.blockX, hit.blockY, hit.blockZ) * 100 / BlockCrop.RIPE);
        }
        int[] soil = Soil.get(world, hit.blockX, y, hit.blockZ);
        for (int i = 0; i < 3; i++) out[i] = (byte) soil[i];
        return out;
    }

    public static boolean hasBees(World world, int x, int y, int z) {
        for (Object o : world.loadedTileEntityList) {
            if (o instanceof TileHive && ((TileHive) o).getDistanceFrom(x, y, z) < 100 && ((TileHive) o).hasBees())
                return true;
        }
        return false;
    }

    /** What wild plants give now and then, so nothing has to be generated in the world */
    public static ItemStack findWild(Block plant, Random rand) {
        if (plant.getMaterial() == net.minecraft.block.material.Material.leaves) {
            return rand.nextInt(70) == 0 ? new ItemStack(PBlocks.fruitSapling, 1, rand.nextInt(13)) : null;
        }
        int roll = rand.nextInt(100);
        if (roll < 8) return new ItemStack(PItems.seeds, 1, rand.nextInt(Crop.values().length));
        return roll < 10 ? new ItemStack(Fruit.values()[13 + rand.nextInt(11)].block) : null;
    }
}
