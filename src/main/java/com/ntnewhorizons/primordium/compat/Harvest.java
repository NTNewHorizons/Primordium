package com.ntnewhorizons.primordium.compat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.item.ItemDrinkware;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.PMaterial;
import com.ntnewhorizons.primordium.item.ToolType;
import com.ntnewhorizons.primordium.recipe.Cooking;
import com.ntnewhorizons.primordium.recipe.Grinding;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Pam's HarvestCraft. Its kitchen tools need iron, so until then the campfire's pot, the quern and a knife do their
 * work. The recipes are read from the crafting table, MineTweaker's changes count too.
 */
public class Harvest {

    private static final String[] POTS = { "toolPot", "toolSaucepan", "toolSkillet" };
    private static final String[] DRINKS = { "juice", "smoothie", "soda", "tea", "coffee", "cider", "lemonade", "water",
        "milk", "drink" };

    private static final List<Cooking.PotRecipe> COOKING = new ArrayList<>();
    private static final List<Grinding.Recipe> GRINDING = new ArrayList<>();
    private static int known = -1;

    public static Item find(String name) {
        return GameRegistry.findItem("harvestcraft", name);
    }

    public static ItemStack item(String name) {
        Item item = find(name);
        return item == null ? null : new ItemStack(item);
    }

    @SuppressWarnings("unchecked")
    public static void register() {
        if (find("potItem") == null) return;
        for (PMaterial material : PMaterial.values()) OreDictionary.registerOre(
            "toolCuttingboard",
            new ItemStack(
                PItems.tools.get(material)
                    .get(ToolType.KNIFE),
                1,
                OreDictionary.WILDCARD_VALUE));
        for (Item jug : new Item[] { PItems.jug, PItems.waterskin, PItems.woodenBucket }) CraftingManager.getInstance()
            .getRecipeList()
            .add(new WaterRecipe(jug));
    }

    /** A sip out of a jug is Pam's fresh water */
    public static class WaterRecipe extends ShapelessOreRecipe {

        WaterRecipe(Item jug) {
            super(item("freshwaterItem"), full(jug));
        }

        private static ItemStack full(Item jug) {
            ItemStack stack = new ItemStack(jug);
            ItemDrinkware.set(stack, Liquid.WATER, ((ItemDrinkware) jug).max);
            return stack;
        }

        @Override
        public boolean matches(InventoryCrafting grid, World world) {
            if (!super.matches(grid, world)) return false;
            for (int i = 0; i < grid.getSizeInventory(); i++) {
                ItemStack stack = grid.getStackInSlot(i);
                if (stack != null && ItemDrinkware.getLiquid(stack) != Liquid.WATER) return false;
            }
            return true;
        }
    }

    public static List<Cooking.PotRecipe> cooking() {
        read();
        return COOKING;
    }

    public static List<Grinding.Recipe> grinding() {
        read();
        return GRINDING;
    }

    private static void read() {
        List<?> recipes = CraftingManager.getInstance()
            .getRecipeList();
        if (known == recipes.size()) return;
        known = recipes.size();
        COOKING.clear();
        GRINDING.clear();
        if (find("potItem") == null) return;
        for (Object recipe : recipes) if (recipe instanceof ShapelessOreRecipe) read((ShapelessOreRecipe) recipe);
    }

    private static void read(ShapelessOreRecipe recipe) {
        boolean pot = false;
        boolean mill = false;
        int water = 0;
        List<List<ItemStack>> inputs = new ArrayList<>();
        for (Object input : recipe.getInput()) {
            List<ItemStack> options = options(input);
            if (options.isEmpty()) return;
            if (isAll(options, POTS)) pot = true;
            else if (isAll(options, "toolMortarandpestle")) mill = true;
            else if (isTool(options)) return;
            else if (isAll(options, "listAllwater")) water++;
            else inputs.add(options);
        }
        ItemStack out = recipe.getRecipeOutput();
        if (pot == mill || out == null || out.getItem() == null) return;
        if (pot) {
            Cooking.PotRecipe cooked = new Cooking.PotRecipe(inputs, Liquid.WATER, water * 250, out);
            if (inputs.size() <= 5 && !inputs.isEmpty() && !isKnown(cooked)) COOKING.add(cooked);
            return;
        }
        if (inputs.isEmpty() || water > 0) return;
        for (List<ItemStack> other : inputs) if (!isSame(other, inputs.get(0))) return;
        List<ItemStack> counted = new ArrayList<>();
        for (ItemStack stack : inputs.get(0)) {
            ItemStack many = stack.copy();
            many.stackSize = inputs.size();
            counted.add(many);
        }
        GRINDING.add(new Grinding.Recipe(counted, out));
    }

    /** Pam has many meals once for the pot and once for the skillet */
    private static boolean isKnown(Cooking.PotRecipe recipe) {
        for (Cooking.PotRecipe other : COOKING) {
            if (!ItemStack.areItemStacksEqual(other.output, recipe.output) || other.amount != recipe.amount
                || other.inputs.size() != recipe.inputs.size()) continue;
            boolean same = true;
            for (int i = 0; i < recipe.inputs.size(); i++) same &= isSame(other.inputs.get(i), recipe.inputs.get(i));
            if (same) return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static List<ItemStack> options(Object input) {
        if (input instanceof ItemStack) return Collections.singletonList((ItemStack) input);
        return input instanceof List ? (List<ItemStack>) input : Collections.<ItemStack>emptyList();
    }

    private static boolean isSame(List<ItemStack> a, List<ItemStack> b) {
        if (a == b) return true;
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!ItemStack.areItemStacksEqual(a.get(i), b.get(i))) return false;
        return true;
    }

    /** Each of them has one of these ore names */
    private static boolean isAll(List<ItemStack> options, String... names) {
        for (ItemStack stack : options) {
            boolean found = false;
            for (String name : names) found |= has(stack, name);
            if (!found) return false;
        }
        return true;
    }

    private static boolean isTool(List<ItemStack> options) {
        for (String name : names(options.get(0))) if (name.startsWith("tool")) return true;
        return false;
    }

    private static List<String> names(ItemStack stack) {
        List<String> names = new ArrayList<>();
        if (stack == null || stack.getItem() == null) return names;
        for (int id : OreDictionary.getOreIDs(stack)) names.add(OreDictionary.getOreName(id));
        return names;
    }

    private static boolean has(ItemStack stack, String name) {
        return names(stack).contains(name);
    }

    /** What eating or drinking this does against thirst */
    public static float waterIn(ItemStack stack) {
        if (stack.getItemUseAction() == EnumAction.drink) return 6;
        for (String name : names(stack)) {
            if (name.equals("listAllfruit") || name.equals("listAllberry")) return 1;
            if (!name.startsWith("food")) continue;
            for (String drink : DRINKS) if (name.endsWith(drink)) return 6;
            if (name.endsWith("soup") || name.endsWith("stew")) return 3;
        }
        return stack.getItem() == Items.melon ? 2 : stack.getItem() == Items.mushroom_stew ? 3 : 0;
    }

    /** Farm animals take Pam's crops as well */
    public static boolean isFeed(EntityAnimal animal, ItemStack stack) {
        if (animal instanceof EntityChicken) return has(stack, "listAllseed");
        return has(stack, animal instanceof EntityPig ? "listAllveggie" : "listAllgrain");
    }
}
