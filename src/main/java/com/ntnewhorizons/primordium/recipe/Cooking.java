package com.ntnewhorizons.primordium.recipe;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraftforge.oredict.OreDictionary;

import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.compat.Harvest;
import com.ntnewhorizons.primordium.food.Liquid;

/** What the campfire, its grill and its pot make */
public class Cooking {

    /** Up to five things in the pot, each of them one of a few stacks, and water */
    public static class PotRecipe {

        public final List<List<ItemStack>> inputs;
        public final Liquid liquid;
        public final int amount;
        public final ItemStack output;

        public PotRecipe(List<List<ItemStack>> inputs, Liquid liquid, int amount, ItemStack output) {
            this.inputs = inputs;
            this.liquid = liquid;
            this.amount = amount;
            this.output = output;
        }

        boolean matches(List<ItemStack> items, Liquid inside, int mb) {
            if (items.size() != inputs.size() || amount > 0 && (inside != liquid || mb < amount)) return false;
            return place(items, 0, new boolean[items.size()]);
        }

        /** Tries every order, an onion may be the onion or any vegetable */
        private boolean place(List<ItemStack> items, int at, boolean[] used) {
            if (at == inputs.size()) return true;
            for (int i = 0; i < used.length; i++) {
                if (used[i] || !fits(inputs.get(at), items.get(i))) continue;
                used[i] = true;
                if (place(items, at + 1, used)) return true;
                used[i] = false;
            }
            return false;
        }

        private static boolean fits(List<ItemStack> options, ItemStack stack) {
            for (ItemStack option : options) if (OreDictionary.itemMatches(option, stack, false)) return true;
            return false;
        }
    }

    private static final List<PotRecipe> OWN = new ArrayList<>();

    private static List<List<ItemStack>> list(ItemStack... stacks) {
        List<List<ItemStack>> list = new ArrayList<>();
        for (ItemStack stack : stacks) list.add(java.util.Collections.singletonList(stack));
        return list;
    }

    public static void register() {
        OWN.add(
            new PotRecipe(
                list(
                    new ItemStack(Blocks.red_mushroom),
                    new ItemStack(Blocks.brown_mushroom),
                    new ItemStack(Items.bowl)),
                Liquid.WATER,
                250,
                new ItemStack(Items.mushroom_stew)));
        ItemStack salt = Harvest.item("saltItem");
        if (salt != null) {
            salt.stackSize = 2;
            OWN.add(new PotRecipe(list(), Liquid.SALT_WATER, 1000, salt));
        }
    }

    public static List<PotRecipe> pot() {
        List<PotRecipe> all = new ArrayList<>(OWN);
        all.addAll(Harvest.cooking());
        return all;
    }

    public static PotRecipe findPot(List<ItemStack> items, Liquid inside, int mb) {
        for (PotRecipe recipe : pot()) if (recipe.matches(items, inside, mb)) return recipe;
        return null;
    }

    /** Sticks turn into torches, food is cooked. Everything else needs a furnace. */
    public static ItemStack roast(ItemStack stack) {
        if (stack == null) return null;
        if (stack.getItem() == Items.stick) return new ItemStack(PBlocks.torch, 2);
        ItemStack out = FurnaceRecipes.smelting()
            .getSmeltingResult(stack);
        return out != null && out.getItem() instanceof ItemFood ? out : null;
    }
}
