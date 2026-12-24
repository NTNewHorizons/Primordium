package com.ntnewhorizons.primordium.recipe;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.item.ItemMold;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.PMaterial;
import com.ntnewhorizons.primordium.item.ToolType;

public class Knapping {

    public enum Material {

        ROCK("rock", 2, 1),
        CLAY("clay", 5, 5),
        FIRE_CLAY("fire_clay", 5, 5),
        LEATHER("leather", 1, 1),
        STRAW("straw", 8, 8);

        public final String texture;
        public final int needed;
        public final int used;

        Material(String texture, int needed, int used) {
            this.texture = texture;
            this.needed = needed;
            this.used = used;
        }
    }

    public static class Recipe {

        public final Material material;
        public final ItemStack output;
        private final int shape;
        /** Bits of the drawn pattern, for the recipe book */
        public final int drawn;

        Recipe(Material material, ItemStack output, String[] pattern) {
            this.material = material;
            this.output = output;
            int bits = 0;
            for (int i = 0; i < 25; i++) if (pattern[i / 5].charAt(i % 5) != ' ') bits |= 1 << i;
            this.drawn = bits;
            this.shape = normalize(bits);
        }
    }

    public static final List<Recipe> RECIPES = new ArrayList<>();

    public static Material materialOf(ItemStack stack) {
        if (stack == null) return null;
        if (stack.getItem() == PItems.rock) return Material.ROCK;
        if (stack.getItem() == Items.clay_ball) return Material.CLAY;
        if (stack.getItem() == PItems.fireClay || Recipes.isOre(stack, "clayFire")) return Material.FIRE_CLAY;
        if (stack.getItem() == Items.leather) return Material.LEATHER;
        if (stack.getItem() == PItems.straw) return Material.STRAW;
        return null;
    }

    public static void add(Material material, ItemStack output, String... pattern) {
        RECIPES.add(new Recipe(material, output, pattern));
    }

    /** Bits are the pieces that are still there, position on the grid doesn't matter */
    public static ItemStack find(Material material, int bits) {
        int shape = normalize(bits);
        for (Recipe recipe : RECIPES)
            if (recipe.material == material && recipe.shape == shape) return recipe.output.copy();
        return null;
    }

    private static int normalize(int bits) {
        if (bits == 0) return 0;
        while ((bits & 0x1F) == 0) bits >>= 5;
        while ((bits & 0x108421) == 0) bits >>= 1;
        return bits;
    }

    public static void register() {
        for (ToolType type : ToolType.values()) {
            if (type.stone)
                add(Material.ROCK, new ItemStack(PItems.heads.get(type), 1, PMaterial.STONE.ordinal()), type.pattern);
        }
        add(
            Material.ROCK,
            new ItemStack(PItems.heads.get(ToolType.KNIFE), 2, PMaterial.STONE.ordinal()),
            "X  X ",
            "XX XX",
            "XX XX",
            "XX XX",
            "XX XX");

        add(Material.CLAY, PItems.unfired.stack("vessel", 1), " XXX ", "XXXXX", "XXXXX", "XXXXX", " XXX ");
        add(Material.CLAY, PItems.unfired.stack("pan", 1), "X   X", "XX XX", " XXX ", "     ", "     ");
        add(Material.CLAY, PItems.unfired.stack("mold_ingot", 2), "XXXX ", "X  X ", "X  X ", "X  X ", "XXXX ");
        add(Material.CLAY, PItems.unfired.stack("jug", 1), " X   ", "XXXX ", "XXX X", "XXXX ", "XXX  ");
        add(Material.CLAY, PItems.unfired.stack("large_vessel", 1), "X   X", "X   X", "X   X", "X   X", "XXXXX");
        add(Material.CLAY, PItems.unfired.stack("bowl", 2), "X   X", " XXX ", "     ", "     ", "     ");
        add(Material.CLAY, PItems.unfired.stack("flower_pot", 2), "X   X", "X   X", " XXX ", "     ", "     ");
        add(Material.CLAY, PItems.unfired.stack("brick", 3), "XXXXX", "XXXXX", "     ", "XXXXX", "XXXXX");
        add(Material.CLAY, PItems.unfired.stack("spindle_head", 1), "  X  ", " XXX ", "XX XX", " XXX ", "  X  ");
        add(Material.CLAY, PItems.unfired.stack("roof_tile", 4), "XX XX", "XX XX", "     ", "XX XX", "XX XX");
        add(Material.CLAY, PItems.unfired.stack("blowpipe", 1), "    X", "   X ", "  X  ", " X   ", "X    ");
        add(Material.CLAY, PItems.unfired.stack("pot", 1), "X   X", "X   X", "XX XX", " XXX ", "     ");
        add(Material.FIRE_CLAY, PItems.unfired.stack("crucible", 1), "X   X", "X   X", "X   X", "XX XX", " XXX ");
        add(Material.FIRE_CLAY, PItems.unfired.stack("fire_brick", 3), "XXXXX", "XXXXX", "     ", "XXXXX", "XXXXX");
        String[][] clothes = { { "XXXXX", "X   X", "X   X", "     ", "     " },
            { "X   X", "XXXXX", "XXXXX", "XXXXX", "XXXXX" }, { "XXXXX", "XX XX", "XX XX", "X   X", "X   X" },
            { "XX   ", "XX   ", "XXXX ", "XXXXX", "     " } };
        net.minecraft.item.Item[] leather = { Items.leather_helmet, Items.leather_chestplate, Items.leather_leggings,
            Items.leather_boots };
        for (int i = 0; i < 4; i++) {
            add(Material.LEATHER, new ItemStack(leather[i]), clothes[i]);
            add(Material.STRAW, new ItemStack(PItems.clothes.get("straw")[i]), clothes[i]);
        }
        add(Material.LEATHER, new ItemStack(PItems.waterskin), " XXX ", "  X  ", " XXX ", "XXXXX", " XXX ");
        add(Material.LEATHER, new ItemStack(PItems.quiver), " XXXX", "XXX X", "XXX X", "XXX X", " XXXX");
        add(Material.LEATHER, new ItemStack(PItems.leatherBag), " X X ", "XXXXX", "XXXXX", "XXXXX", " XXX ");
        add(
            Material.LEATHER,
            new ItemStack(PItems.material.get("leather_strap"), 3),
            "X X X",
            "X X X",
            "X X X",
            "X X X",
            "X X X");
        add(Material.STRAW, new ItemStack(PItems.basket), "X   X", "XXXXX", "XX XX", "XXXXX", " XXX ");
        add(
            Material.STRAW,
            new ItemStack(PItems.material.get("cordage"), 4),
            "X    ",
            " X   ",
            "  X  ",
            "   X ",
            "    X");
        add(
            Material.STRAW,
            new ItemStack(PItems.material.get("wicker"), 2),
            "X X X",
            " X X ",
            "X X X",
            " X X ",
            "X X X");
        for (int i = 1; i <= ToolType.values().length; i++) {
            add(
                Material.CLAY,
                PItems.unfired.stack("mold_" + ItemMold.name(i), 1),
                invert(ToolType.values()[i - 1].pattern));
        }
    }

    /** A mold is the hole the tool head leaves in a slab of clay */
    private static String[] invert(String[] pattern) {
        String[] out = new String[5];
        for (int i = 0; i < 5; i++) {
            out[i] = pattern[i].replace('X', '#')
                .replace(' ', 'X')
                .replace('#', ' ');
        }
        return out;
    }
}
