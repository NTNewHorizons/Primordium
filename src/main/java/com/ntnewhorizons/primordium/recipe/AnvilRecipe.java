package com.ntnewhorizons.primordium.recipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.heat.Meltable;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.ItemPart;
import com.ntnewhorizons.primordium.item.ItemPrimArmor;
import com.ntnewhorizons.primordium.item.ItemToolHead;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.PMaterial;
import com.ntnewhorizons.primordium.item.ToolType;

public class AnvilRecipe {

    public static final int LIMIT = 145;
    /** Light hit, medium hit, hard hit, draw, punch, bend, upset, shrink */
    public static final int[] MOVES = { -3, -6, -9, -15, 2, 7, 13, 16 };
    public static final int HIT = 0;
    public static final int DRAW = 3;
    public static final int PUNCH = 4;
    public static final int BEND = 5;
    public static final int UPSET = 6;
    public static final int SHRINK = 7;

    public static final List<AnvilRecipe> RECIPES = new ArrayList<>();

    public final String id;
    public final Metal metal;
    /** What goes in: "ingot", a part's id or "bloom" */
    public final String input;
    public final int count;
    public final ItemStack output;
    public final int tier;
    /** What the last and the second last move have to be */
    public final int last;
    public final int second;

    private AnvilRecipe(String id, Metal metal, String input, int count, ItemStack output, int tier, int last,
        int second) {
        this.id = id;
        this.metal = metal;
        this.input = input;
        this.count = count;
        this.output = output;
        this.tier = tier;
        this.last = last;
        this.second = second;
    }

    public boolean matches(ItemStack stack) {
        return stack != null && stack.stackSize >= count && isInput(stack, metal, input);
    }

    public static boolean isInput(ItemStack stack, Metal metal, String input) {
        if (stack == null) return false;
        if (input.equals("bloom")) return stack.getItem() == PItems.bloom;
        if (stack.getItem() instanceof ItemPart) return ((ItemPart) stack.getItem()).kind.id()
            .equals(input) && ItemPart.metal(stack) == metal;
        if (!input.equals("ingot")) return false;
        Meltable melt = Meltable.of(stack);
        return melt != null && melt.metal == metal && Recipes.isIngot(stack);
    }

    public int workingTemp() {
        return (int) (metal.melting * 0.6F);
    }

    /** Where the pointer has to end up, the same all through one world */
    public int target(World world) {
        return 40 + new Random(world.getSeed() * 31 + id.hashCode()).nextInt(75);
    }

    public static boolean fits(int rule, int move) {
        return rule == HIT ? move >= 0 && move <= 2 : rule == move;
    }

    public static int category(int move) {
        return move <= 2 ? HIT : move;
    }

    /** Fewest moves that solve this plan for a target */
    public int minimumMoves(int target) {
        int best = Integer.MAX_VALUE;
        for (int a = 0; a < MOVES.length; a++) {
            if (!fits(second, a)) continue;
            for (int b = 0; b < MOVES.length; b++) {
                if (!fits(last, b)) continue;
                int start = target - MOVES[b] - MOVES[a];
                if (start < 0 || start > LIMIT || start + MOVES[a] < 0 || start + MOVES[a] > LIMIT) continue;
                int moves = distance(start);
                if (moves >= 0) best = Math.min(best, moves + 2);
            }
        }
        return best;
    }

    private static int distance(int goal) {
        int[] dist = new int[LIMIT + 1];
        java.util.Arrays.fill(dist, -1);
        dist[0] = 0;
        java.util.ArrayDeque<Integer> queue = new java.util.ArrayDeque<>();
        queue.add(0);
        while (!queue.isEmpty()) {
            int at = queue.poll();
            if (at == goal) return dist[at];
            for (int move : MOVES) {
                int next = at + move;
                if (next < 0 || next > LIMIT || dist[next] >= 0) continue;
                dist[next] = dist[at] + 1;
                queue.add(next);
            }
        }
        return -1;
    }

    public static int quality(int moves, int minimum) {
        if (moves * 2 <= minimum * 3) return 4;
        if (moves <= minimum * 2) return 3;
        if (moves <= minimum * 5) return 2;
        return moves <= minimum * 10 ? 1 : 0;
    }

    public static List<AnvilRecipe> forInput(ItemStack stack) {
        List<AnvilRecipe> list = new ArrayList<>();
        for (AnvilRecipe recipe : RECIPES) if (recipe.matches(stack)) list.add(recipe);
        return list;
    }

    public static void add(String id, Metal metal, String input, int count, ItemStack output, int last, int second) {
        if (output != null) RECIPES
            .add(new AnvilRecipe(id + "_" + metal.id(), metal, input, count, output, metal.anvilTier(), last, second));
    }

    public static void register() {
        RECIPES.add(new AnvilRecipe("bloom", Metal.IRON, "bloom", 1, new ItemStack(Items.iron_ingot), 2, HIT, HIT));
        add("carbon", Metal.PIG_IRON, "ingot", 1, Recipes.ingot(Metal.STEEL), HIT, HIT);
        for (PMaterial material : PMaterial.values()) {
            if (material.metal == null) continue;
            for (ToolType type : ToolType.values()) {
                int[] rules = rules(type);
                add(
                    type.id(),
                    material.metal,
                    "ingot",
                    type.units / Metal.INGOT,
                    new ItemStack(PItems.heads.get(type), 1, material.ordinal()),
                    rules[0],
                    rules[1]);
            }
        }
        for (Metal metal : Metal.values()) {
            if (!ItemPart.exists(metal)) continue;
            add("sheet", metal, "double_ingot", 1, part(ItemPart.Kind.SHEET, metal, 1), HIT, HIT);
            add("rod", metal, "ingot", 1, part(ItemPart.Kind.ROD, metal, 2), DRAW, DRAW);
            if (!PBlocks.lamps.containsKey(metal)) continue;
            add("lamp", metal, "ingot", 1, new ItemStack(PItems.lampFrame, 1, metal.ordinal()), BEND, BEND);
            add("trapdoor", metal, "sheet", 1, new ItemStack(PBlocks.metalTrapdoors.get(metal)), DRAW, BEND);
            add("bars", metal, "sheet", 1, new ItemStack(PBlocks.metalBars.get(metal), 8), PUNCH, UPSET);
            add("chain", metal, "rod", 1, new ItemStack(PBlocks.metalChains.get(metal), 4), BEND, DRAW);
        }
        String[] pieces = ItemPrimArmor.PIECES;
        String[] from = { "double_sheet", "double_sheet", "double_sheet", "sheet" };
        int[] amount = { 1, 2, 2, 2 };
        for (PMaterial material : PMaterial.values()) {
            if (material.metal == null) continue;
            for (int i = 0; i < 4; i++) add(
                pieces[i],
                material.metal,
                from[i],
                amount[i],
                new ItemStack(PItems.armor.get(material)[i]),
                i == 0 ? HIT : BEND,
                i == 2 ? DRAW : HIT);
            add("shield", material.metal, "double_sheet", 1, new ItemStack(PItems.shields.get(material)), UPSET, BEND);
            add("fish_hook", material.metal, "rod", 1, new ItemStack(PItems.material.get("fish_hook")), BEND, DRAW);
        }
        add("tuyere", Metal.COPPER, "sheet", 1, new ItemStack(PItems.tuyere, 1, 160), BEND, BEND);
        add("tuyere", Metal.BRONZE, "sheet", 1, new ItemStack(PItems.tuyere), BEND, BEND);
        add("tuyere", Metal.IRON, "sheet", 1, new ItemStack(PItems.tuyere), BEND, BEND);
        add("grill", Metal.IRON, "sheet", 1, new ItemStack(PItems.grill), DRAW, PUNCH);
        add("horse_armor", Metal.IRON, "double_sheet", 3, new ItemStack(Items.iron_horse_armor), BEND, HIT);
        add("horse_armor", Metal.GOLD, "double_sheet", 3, new ItemStack(Items.golden_horse_armor), BEND, HIT);
        add("bucket", Metal.IRON, "sheet", 1, new ItemStack(Items.bucket), BEND, BEND);
        add("bucket", Metal.RED_STEEL, "sheet", 1, new ItemStack(PItems.redBucket), BEND, BEND);
        add("bucket", Metal.BLUE_STEEL, "sheet", 1, new ItemStack(PItems.blueBucket), BEND, BEND);
        for (Metal metal : new Metal[] { Metal.GOLD, Metal.BRASS, Metal.BRONZE })
            add("bell", metal, "ingot", 3, new ItemStack(PBlocks.bell), SHRINK, HIT);
    }

    private static ItemStack part(ItemPart.Kind kind, Metal metal, int count) {
        return new ItemStack(PItems.parts.get(kind), count, metal.ordinal());
    }

    /** What two hot pieces turn into with flux between them */
    public static ItemStack weld(ItemStack a, ItemStack b) {
        for (Metal metal : Metal.values()) {
            if (!ItemPart.exists(metal)) continue;
            if (isInput(a, metal, "ingot") && isInput(b, metal, "ingot"))
                return part(ItemPart.Kind.DOUBLE_INGOT, metal, 1);
            if (isInput(a, metal, "sheet") && isInput(b, metal, "sheet"))
                return part(ItemPart.Kind.DOUBLE_SHEET, metal, 1);
        }
        Item blade = PItems.heads.get(ToolType.KNIFE);
        if (a != null && b != null && a.getItem() == blade && a.isItemEqual(b) && a.getItemDamage() > 0)
            return new ItemStack(PItems.shears.get(ItemToolHead.material(a)));
        return null;
    }

    public static Metal weldMetal(ItemStack stack) {
        if (stack.getItem() instanceof ItemPart) return ItemPart.metal(stack);
        if (stack.getItem() instanceof ItemToolHead) return ItemToolHead.material(stack).metal;
        return Meltable.of(stack).metal;
    }

    private static int[] rules(ToolType type) {
        switch (type) {
            case PICKAXE:
                return new int[] { PUNCH, BEND };
            case AXE:
                return new int[] { PUNCH, HIT };
            case SHOVEL:
                return new int[] { PUNCH, DRAW };
            case HOE:
                return new int[] { BEND, HIT };
            case SWORD:
                return new int[] { HIT, BEND };
            case KNIFE:
                return new int[] { HIT, DRAW };
            case HAMMER:
                return new int[] { PUNCH, SHRINK };
            case JAVELIN:
                return new int[] { HIT, HIT };
            case MACE:
                return new int[] { SHRINK, HIT };
            case CHISEL:
                return new int[] { DRAW, HIT };
            case SCYTHE:
                return new int[] { HIT, BEND };
            case PROPICK:
                return new int[] { DRAW, PUNCH };
            case TROWEL:
                return new int[] { BEND, UPSET };
            default:
                return new int[] { HIT, UPSET };
        }
    }
}
