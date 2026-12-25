package com.ntnewhorizons.primordium.recipe;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.ntnewhorizons.primordium.compat.Harvest;
import com.ntnewhorizons.primordium.item.PItems;

/** What a quern does */
public class Grinding {

    public static class Recipe {

        /** Any of these, all with the same count */
        public final List<ItemStack> inputs;
        public final ItemStack output;

        public Recipe(List<ItemStack> inputs, ItemStack output) {
            this.inputs = inputs;
            this.output = output;
        }

        public int count() {
            return inputs.get(0).stackSize;
        }

        boolean takes(ItemStack stack) {
            for (ItemStack input : inputs) if (OreDictionary.itemMatches(input, stack, false)) return true;
            return false;
        }
    }

    private static final List<Recipe> OWN = new ArrayList<>();

    private static void add(ItemStack input, ItemStack output) {
        List<ItemStack> inputs = new ArrayList<>();
        inputs.add(input);
        OWN.add(new Recipe(inputs, output));
    }

    public static void register() {
        add(new ItemStack(PItems.rock), new ItemStack(PItems.material.get("flux")));
        add(new ItemStack(Items.bone), new ItemStack(Items.dye, 5, 15));
        add(new ItemStack(Items.reeds), new ItemStack(Items.sugar, 2));
    }

    public static List<Recipe> all() {
        List<Recipe> all = new ArrayList<>(OWN);
        for (Recipe recipe : Harvest.grinding()) if (find(OWN, recipe.inputs.get(0)) == null) all.add(recipe);
        return all;
    }

    private static Recipe find(List<Recipe> list, ItemStack stack) {
        for (Recipe recipe : list) if (recipe.takes(stack)) return recipe;
        return null;
    }

    public static Recipe find(ItemStack stack) {
        if (stack == null) return null;
        Recipe own = find(OWN, stack);
        return own == null ? find(Harvest.grinding(), stack) : own;
    }
}
