package com.ntnewhorizons.primordium.farm;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.item.ItemPrimFood;
import com.ntnewhorizons.primordium.item.PItems;

/** Crops by name, what they take from the soil and what they give */
public enum Crop {

    BARLEY(0, "barley_grain", 2),
    RYE(1, "rye_grain", 2),
    OAT(1, "oat_grain", 2),
    RICE(1, "rice_grain", 2),
    MAIZE(0, "maize_grain", 2),
    TOMATO(2, "tomato", 3),
    ONION(0, "onion", 2),
    CABBAGE(0, "cabbage", 1),
    GARLIC(0, "garlic", 3),
    YELLOW_PEPPER(2, "yellow_pepper", 2),
    RED_PEPPER(2, "red_pepper", 2),
    SOYBEAN(-1, "soybean", 3),
    GREEN_BEAN(-1, "green_bean", 3),
    BLACK_EYED_PEA(-1, "black_eyed_pea", 3),
    LENTIL(-1, "lentil", 3),
    PEANUT(-1, "peanut", 3),
    ALFALFA(-1, "alfalfa", 2),
    SQUASH(2, "squash", 2),
    CASSAVA(1, "cassava", 2),
    BEET(2, "beet", 2),
    RADISH(2, "radish", 2),
    GRAPE(2, "grape", 3),
    JUTE(2, "jute", 2),
    FLAX(1, "flax", 2),
    COTTON(1, "cotton", 2),
    PAPYRUS(1, "papyrus", 2),
    AGAVE(2, "agave", 2),
    CANOLA(1, "canola", 3),
    MADDER(1, "madder", 2),
    WELD(1, "weld", 2),
    WOAD(1, "woad", 2);

    /** 0 nitrogen, 1 phosphorus, 2 potassium, -1 is a bean that gives nitrogen back */
    public final int eats;
    private final String product;
    public final int amount;
    public BlockCrop block;

    Crop(int eats, String product, int amount) {
        this.eats = eats;
        this.product = product;
        this.amount = amount;
    }

    public String id() {
        return name().toLowerCase();
    }

    public ItemStack getProduct(int count) {
        return ItemPrimFood.isFood(product) ? PItems.food.stack(product, count)
            : new ItemStack(PItems.material.get(product), count);
    }

    public static boolean plantSeed(Crop crop, ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
        int side) {
        if (side != 1 || world.getBlock(x, y, z) != Blocks.farmland
            || !world.isAirBlock(x, y + 1, z)
            || !player.canPlayerEdit(x, y + 1, z, side, stack)) return false;
        if (!world.isRemote) {
            world.setBlock(x, y + 1, z, crop.block);
            stack.stackSize--;
        }
        return true;
    }
}
