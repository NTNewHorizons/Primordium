package com.ntnewhorizons.primordium.recipe;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.food.FoodRot;
import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.item.PItems;

/** What a barrel does. Either a liquid turns into another, or items soak in it. */
public class Brewing {

    private static final int HOURS_8 = 8000;
    private static final int DAY = 24000;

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
            return liquid == from && stack != null
                && stack.getItem() == input
                && (meta == stack.getItemDamage() || meta == 32767);
        }
    }

    public static final List<Recipe> RECIPES = new ArrayList<>();

    private static ItemStack m(String name) {
        return new ItemStack(PItems.material.get(name));
    }

    private static ItemStack food(String name) {
        return PItems.food.stack(name, 1);
    }

    private static void mix(ItemStack input, int perItem, Liquid from, Liquid to, int time) {
        RECIPES.add(new Recipe(input, from, to, perItem, null, time));
    }

    private static void soak(ItemStack input, Liquid in, int amount, ItemStack output, int time) {
        RECIPES.add(new Recipe(input, in, null, amount, output, time));
    }

    public static void register() {
        mix(m("lime"), 1000, Liquid.WATER, Liquid.LIMEWATER, 20);
        mix(m("flux"), 500, Liquid.WATER, Liquid.LIMEWATER, 20);
        mix(m("tannin_bark"), 1000, Liquid.WATER, Liquid.TANNIN, HOURS_8);
        mix(m("salt"), 500, Liquid.WATER, Liquid.BRINE, 20);
        mix(m("wood_ash"), 500, Liquid.WATER, Liquid.LYE, 200);
        mix(m("olive_paste"), 250, Liquid.WATER, Liquid.OLIVE_OIL, 1000);
        mix(food("barley_flour"), 500, Liquid.WATER, Liquid.BEER, DAY);
        mix(food("rye_flour"), 500, Liquid.WATER, Liquid.BEER, DAY);
        mix(food("wheat_flour"), 500, Liquid.WATER, Liquid.BEER, DAY);
        mix(food("maize_flour"), 500, Liquid.WATER, Liquid.BEER, DAY);
        mix(food("rice_flour"), 500, Liquid.WATER, Liquid.SAKE, DAY);
        mix(new ItemStack(Items.apple), 250, Liquid.WATER, Liquid.CIDER, DAY);
        mix(food("green_apple"), 250, Liquid.WATER, Liquid.CIDER, DAY);
        mix(food("grape"), 250, Liquid.WATER, Liquid.WINE, DAY);
        mix(food("honey"), 500, Liquid.WATER, Liquid.MEAD, DAY);
        mix(new ItemStack(Items.sugar), 250, Liquid.WATER, Liquid.SUGAR_WASH, DAY);
        mix(new ItemStack(Items.potato), 250, Liquid.WATER, Liquid.POTATO_MASH, DAY);
        mix(m("agave"), 250, Liquid.WATER, Liquid.AGAVE_MASH, DAY);
        for (Liquid liquid : Liquid.values()) if (liquid.alcohol > 0)
            for (String fruit : new String[] { "cherry", "plum", "peach", "grape", "strawberry", "cranberry" })
                mix(food(fruit), 1000, liquid, Liquid.VINEGAR, HOURS_8);
        String[] sizes = { "small", "medium", "large" };
        for (int i = 0; i < 3; i++) {
            soak(m("raw_hide_" + sizes[i]), Liquid.LIMEWATER, 200 + i * 100, m("soaked_hide_" + sizes[i]), HOURS_8);
            soak(m("scraped_hide_" + sizes[i]), Liquid.WATER, 200 + i * 100, m("prepared_hide_" + sizes[i]), HOURS_8);
            soak(
                m("prepared_hide_" + sizes[i]),
                Liquid.TANNIN,
                200 + i * 100,
                new ItemStack(Items.leather, 1 + i),
                HOURS_8);
        }
        soak(new ItemStack(Blocks.sand), Liquid.LIMEWATER, 100, new ItemStack(PItems.material.get("mortar"), 8), 1000);
        soak(m("jute"), Liquid.WATER, 200, m("jute_fiber"), HOURS_8);
        soak(m("flax"), Liquid.WATER, 200, m("flax_fiber"), HOURS_8);
        soak(m("papyrus_strip"), Liquid.WATER, 100, m("pulp"), 1000);
        soak(new ItemStack(Items.dye, 1, 15), Liquid.LIMEWATER, 250, m("glue"), HOURS_8);
        soak(m("rennet"), Liquid.MILK, 1000, PItems.food.stack("cheese", 2), HOURS_8);
        soak(food("cabbage"), Liquid.BRINE, 125, food("sauerkraut"), HOURS_8);
        soak(m("wool_cloth"), Liquid.LYE, 100, m("wool_felt"), 1000);
    }

    public static Recipe find(ItemStack stack, Liquid liquid) {
        if (stack == null || liquid == null) return null;
        for (Recipe recipe : RECIPES) if (recipe.matches(stack, liquid)) return recipe;
        // any other food keeps longer after a bath in brine or vinegar
        if (stack.getItem() instanceof ItemFood && FoodRot.rots(stack)
            && (liquid == Liquid.BRINE || liquid == Liquid.VINEGAR)) {
            FoodRot.Kept kind = liquid == Liquid.BRINE ? FoodRot.Kept.BRINED : FoodRot.Kept.PICKLED;
            if (FoodRot.has(stack, kind) || liquid == Liquid.VINEGAR && !FoodRot.has(stack, FoodRot.Kept.BRINED))
                return null;
            ItemStack out = stack.copy();
            out.stackSize = 1;
            FoodRot.keep(out, kind);
            return new Recipe(stack, liquid, null, 125, out, 4000);
        }
        return null;
    }
}
