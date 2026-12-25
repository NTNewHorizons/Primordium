package com.ntnewhorizons.primordium.recipe;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.item.PItems;

/** What a barrel does. Either a liquid turns into another, or items soak in it. */
public class Brewing {

    private static final int HOURS_8 = 8000;

    public static class Recipe {

        public final Item input;
        public final int meta;
        public final Liquid from;
        /** Becomes this, or null when the items change instead */
        public final Liquid to;
        /** For liquids the mB one item is enough for, for items the mB one item uses up */
        public final int amount;
        public final ItemStack output;
        public final int time;

        Recipe(ItemStack input, Liquid from, Liquid to, int amount, ItemStack output, int time) {
            this.input = input.getItem();
            this.meta = input.getItemDamage();
            this.from = from;
            this.to = to;
            this.amount = amount;
            this.output = output;
            this.time = time;
        }

        boolean matches(ItemStack stack, Liquid liquid) {
            return liquid == from && stack != null && stack.getItem() == input && meta == stack.getItemDamage();
        }

        /** Works in an open barrel too */
        public boolean isQuick() {
            return time <= 200;
        }
    }

    public static final List<Recipe> RECIPES = new ArrayList<>();

    private static ItemStack m(String name) {
        return new ItemStack(PItems.material.get(name));
    }

    private static void mix(ItemStack input, int perItem, Liquid to, int time) {
        RECIPES.add(new Recipe(input, Liquid.WATER, to, perItem, null, time));
    }

    private static void soak(ItemStack input, Liquid in, int amount, ItemStack output) {
        RECIPES.add(new Recipe(input, in, null, amount, output, HOURS_8));
    }

    public static void register() {
        mix(m("flux"), 500, Liquid.LIMEWATER, 20);
        mix(m("tannin_bark"), 1000, Liquid.TANNIN, HOURS_8);
        String[] sizes = { "small", "medium", "large" };
        for (int i = 0; i < 3; i++) {
            int amount = 200 + i * 100;
            soak(m("raw_hide_" + sizes[i]), Liquid.LIMEWATER, amount, m("soaked_hide_" + sizes[i]));
            soak(m("scraped_hide_" + sizes[i]), Liquid.WATER, amount, m("prepared_hide_" + sizes[i]));
            soak(m("prepared_hide_" + sizes[i]), Liquid.TANNIN, amount, new ItemStack(Items.leather, 1 + i));
        }
    }

    public static Recipe find(ItemStack stack, Liquid liquid) {
        for (Recipe recipe : RECIPES) if (recipe.matches(stack, liquid)) return recipe;
        return null;
    }
}
