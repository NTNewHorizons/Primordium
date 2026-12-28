package com.ntnewhorizons.primordium.nei;

import java.util.List;
import java.util.Map;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraftforge.oredict.OreDictionary;

import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.heat.Meltable;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.ItemLiquid;
import com.ntnewhorizons.primordium.item.ItemMold;
import com.ntnewhorizons.primordium.item.ItemPan;
import com.ntnewhorizons.primordium.item.ItemPart;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.PMaterial;
import com.ntnewhorizons.primordium.item.ToolType;
import com.ntnewhorizons.primordium.recipe.AnvilRecipe;
import com.ntnewhorizons.primordium.recipe.Brewing;
import com.ntnewhorizons.primordium.recipe.Cooking;
import com.ntnewhorizons.primordium.recipe.Firing;
import com.ntnewhorizons.primordium.recipe.Grinding;
import com.ntnewhorizons.primordium.recipe.Knapping;
import com.ntnewhorizons.primordium.recipe.Recipes;

import codechicken.nei.recipe.IUsageHandler;

/** NEI keeps the class names, see the list in CommonProxy */
public class Pages {

    public static PrimHandler[] all() {
        return new PrimHandler[] { new InWorldPage(), new KnappingPage(), new CampfirePage(), new PotPage(),
            new KilnPage(), new MeltingPage(), new AlloyPage(), new CastingPage(), new AnvilPage(), new WeldingPage(),
            new BloomeryPage(), new BlastFurnacePage(), new BarrelPage(), new GrindingPage(), new WashingPage() };
    }

    private static ItemStack tool(PMaterial material, ToolType type) {
        return new ItemStack(
            PItems.tools.get(material)
                .get(type));
    }

    private static ItemStack coal(int count) {
        return new ItemStack(Items.coal, count, 1);
    }

    private static ItemStack logs(int count) {
        return new ItemStack(Blocks.log, count, OreDictionary.WILDCARD_VALUE);
    }

    private static Object[] anvils() {
        java.util.List<Object> list = new java.util.ArrayList<>(PBlocks.anvils.values());
        list.add(0, PBlocks.anvilStone);
        return list.toArray();
    }

    /** What happens without a window */
    public static class InWorldPage extends PrimHandler {

        public InWorldPage() {
            super("in_world");
        }

        private static Entry how(String name, ItemStack output, ItemStack... inputs) {
            return new Entry(output, inputs)
                .text(tr("nei.primordium.how." + name), tr("nei.primordium.how." + name + ".2"));
        }

        @Override
        protected void collect(List<Entry> list) {
            ItemStack axe = tool(PMaterial.STONE, ToolType.AXE);
            ItemStack firestarter = new ItemStack(PItems.firestarter);
            list.add(how("rock", new ItemStack(PItems.rock)));
            list.add(
                how(
                    "straw",
                    new ItemStack(PItems.straw),
                    tool(PMaterial.STONE, ToolType.KNIFE),
                    new ItemStack(Blocks.tallgrass, 1, 1)));
            list.add(how("resin", new ItemStack(PItems.material.get("resin")), axe, logs(1)));
            list.add(
                how(
                    "campfire",
                    new ItemStack(PBlocks.campfire),
                    new ItemStack(Items.stick, 3),
                    logs(1),
                    new ItemStack(PItems.straw),
                    firestarter));
            list.add(how("charcoal", coal(6), logs(16), firestarter));
            list.add(how("forge", new ItemStack(PBlocks.forge), coal(7), firestarter));
            list.add(
                how(
                    "stone_anvil",
                    new ItemStack(PBlocks.anvilStone),
                    tool(PMaterial.STONE, ToolType.HAMMER),
                    new ItemStack(Blocks.stone)));
            list.add(
                how(
                    "straw_bed",
                    new ItemStack(PBlocks.strawBed),
                    new ItemStack(PBlocks.thatch, 2),
                    new ItemStack(PItems.material.get("raw_hide_large"))));
            for (String size : new String[] { "small", "medium", "large" })
                list.add(how("hide_" + size, new ItemStack(PItems.material.get("raw_hide_" + size))));
            list.add(how("horse_meat", new ItemStack(PItems.horseMeat)));
            list.add(how("horn", new ItemStack(PItems.material.get("horn"))));
            for (String ore : PItems.ORES)
                if (!ore.equals("tin")) list.add(how("small_ore", PItems.smallOre.stack(ore, 1)));
        }
    }

    public static class KnappingPage extends PrimHandler {

        public KnappingPage() {
            super("knapping", PItems.rock, Items.clay_ball, Items.leather, PItems.straw);
        }

        /** The stations are the ingredients here, clay should not list what is made of rock */
        @Override
        public IUsageHandler getUsageAndCatalystHandler(String inputId, Object... ingredients) {
            return getUsageHandler(inputId, ingredients);
        }

        @Override
        protected void collect(List<Entry> list) {
            for (Knapping.Recipe recipe : Knapping.RECIPES) {
                Entry entry;
                if (recipe.material == Knapping.Material.FIRE_CLAY) {
                    entry = new Entry(recipe.output).any(many(OreDictionary.getOres("clayFire"), recipe.material.used));
                } else {
                    Item input = recipe.material == Knapping.Material.ROCK ? PItems.rock
                        : recipe.material == Knapping.Material.CLAY ? Items.clay_ball
                            : recipe.material == Knapping.Material.LEATHER ? Items.leather : PItems.straw;
                    entry = new Entry(recipe.output, new ItemStack(input, recipe.material.used));
                }
                entry.shape = recipe;
                list.add(entry);
            }
        }
    }

    private static List<ItemStack> many(List<ItemStack> stacks, int count) {
        List<ItemStack> list = new java.util.ArrayList<>();
        for (ItemStack stack : stacks) {
            if (Recipes.isStandIn(stack)) continue;
            ItemStack copy = stack.copy();
            copy.stackSize = count;
            list.add(copy);
        }
        return list;
    }

    public static class CampfirePage extends PrimHandler {

        public CampfirePage() {
            super("campfire", PBlocks.campfire, PItems.grill);
        }

        @Override
        protected void collect(List<Entry> list) {
            list.add(new Entry(Cooking.roast(new ItemStack(Items.stick)), new ItemStack(Items.stick)));
            for (Object key : FurnaceRecipes.smelting()
                .getSmeltingList()
                .keySet()) {
                ItemStack out = Cooking.roast((ItemStack) key);
                if (out != null) list.add(new Entry(out, ((ItemStack) key).copy()));
            }
        }
    }

    public static class PotPage extends PrimHandler {

        public PotPage() {
            super("pot", PItems.pot, PBlocks.campfire);
        }

        @Override
        protected void collect(List<Entry> list) {
            for (Cooking.PotRecipe recipe : Cooking.pot()) {
                Entry entry = new Entry(recipe.output);
                for (List<ItemStack> input : recipe.inputs) entry.any(input);
                if (recipe.amount > 0) entry.text(recipe.liquid.getName() + " " + recipe.amount + " mB");
                list.add(entry);
            }
        }
    }

    public static class KilnPage extends PrimHandler {

        public KilnPage() {
            super("pit_kiln", PItems.firestarter);
        }

        @Override
        protected void collect(List<Entry> list) {
            for (Map.Entry<String, ItemStack> fired : Firing.FIRED.entrySet()) list.add(
                new Entry(
                    fired.getValue(),
                    PItems.unfired.stack(fired.getKey(), 1),
                    new ItemStack(PItems.straw, 8),
                    logs(8)).text(tr("nei.primordium.pit_kiln.how"), tr("nei.primordium.pit_kiln.how.2")));
        }
    }

    public static class MeltingPage extends PrimHandler {

        public MeltingPage() {
            super("melting", PItems.vessel, PBlocks.crucible, PBlocks.forge);
        }

        @Override
        protected void collect(List<Entry> list) {
            for (Metal metal : Metal.values()) for (String kind : new String[] { "oreSmall", "ore", "ingot" }) {
                List<ItemStack> ores = OreDictionary.getOres(kind + metal.dict);
                ItemStack ingot = Recipes.ingot(metal);
                if (ores.isEmpty() || ingot == null || Meltable.of(ores.get(0)) == null) continue;
                int count = Metal.INGOT / Meltable.of(ores.get(0)).units;
                list.add(
                    new Entry(ingot).any(many(ores, count))
                        .text(metal.melting + " C", tr("gui.primordium.units", metal.getName(), Metal.INGOT)));
            }
        }
    }

    public static class AlloyPage extends PrimHandler {

        public AlloyPage() {
            super("alloy", PItems.vessel, PBlocks.crucible);
        }

        @Override
        protected void collect(List<Entry> list) {
            for (Object[] alloy : Metal.alloys()) {
                Entry entry = new Entry(Recipes.ingot((Metal) alloy[0]));
                StringBuilder text = new StringBuilder();
                for (int i = 1; i < alloy.length; i += 3) {
                    entry.any(many(OreDictionary.getOres("ingot" + ((Metal) alloy[i]).dict), i == 1 ? 9 : 1));
                    text.append(i > 1 ? " : " : "")
                        .append(alloy[i + 1])
                        .append('-')
                        .append(alloy[i + 2])
                        .append('%');
                }
                entry.output.stackSize = 10;
                list.add(entry.text(text.toString(), tr("nei.primordium.alloy.how")));
            }
        }
    }

    public static class CastingPage extends PrimHandler {

        public CastingPage() {
            super("casting", PItems.vessel, PBlocks.crucible, PBlocks.moldTable, PBlocks.forge);
        }

        @Override
        protected void collect(List<Entry> list) {
            for (Metal metal : Metal.values()) for (int i = 0; i <= ToolType.values().length; i++) {
                ItemStack mold = new ItemStack(PItems.mold, 1, i);
                if (!ItemMold.accepts(mold, metal)) continue;
                int units = ItemMold.units(mold);
                ItemStack ingot = Recipes.ingot(metal);
                ingot.stackSize = units / Metal.INGOT;
                list.add(
                    new Entry(ItemMold.result(ItemMold.fill(mold, metal, 100)), mold, ingot).text(
                        tr("gui.primordium.units", metal.getName(), units),
                        metal.melting + " C, " + tr("nei.primordium.casting.how")));
            }
        }
    }

    private static ItemStack input(Metal metal, String kind, int count) {
        if (kind.equals("bloom")) return new ItemStack(PItems.bloom);
        if (kind.equals("ingot")) {
            ItemStack ingot = Recipes.ingot(metal);
            ingot.stackSize = count;
            return ingot;
        }
        for (ItemPart part : PItems.parts.values()) if (part.kind.id()
            .equals(kind)) return new ItemStack(part, count, metal.ordinal());
        throw new IllegalArgumentException(kind);
    }

    public static class AnvilPage extends PrimHandler {

        public AnvilPage() {
            super("anvil", anvils());
        }

        @Override
        protected void collect(List<Entry> list) {
            for (AnvilRecipe recipe : AnvilRecipe.RECIPES) list.add(
                new Entry(recipe.output, input(recipe.metal, recipe.input, recipe.count)).text(
                    tr("nei.primordium.anvil.tier", recipe.tier),
                    tr("nei.primordium.heat", recipe.workingTemp())));
        }
    }

    private static List<ItemStack> fluxes() {
        List<ItemStack> list = new java.util.ArrayList<>();
        list.add(new ItemStack(PItems.material.get("flux")));
        if (Recipes.ntmFlux() != null) list.add(new ItemStack(Recipes.ntmFlux()));
        return list;
    }

    public static class WeldingPage extends PrimHandler {

        public WeldingPage() {
            super("welding", anvils());
        }

        @Override
        protected void collect(List<Entry> list) {
            for (PMaterial material : PMaterial.values()) {
                if (material.metal == null) continue;
                Metal metal = material.metal;
                ItemStack blade = new ItemStack(PItems.heads.get(ToolType.KNIFE), 1, material.ordinal());
                for (ItemStack half : new ItemStack[] { input(metal, "ingot", 1), input(metal, "sheet", 1), blade })
                    list.add(
                        new Entry(AnvilRecipe.weld(half, half), half, half.copy()).any(fluxes())
                            .text(
                                tr("nei.primordium.anvil.tier", Math.max(0, metal.anvilTier() - 1)),
                                tr("nei.primordium.heat", metal.melting * 3 / 4)));
            }
        }
    }

    public static class BloomeryPage extends PrimHandler {

        public BloomeryPage() {
            super("bloomery", PBlocks.bloomery);
        }

        @Override
        protected void collect(List<Entry> list) {
            for (String kind : new String[] { "oreIron", "oreSmallIron", "dustIron" }) list.add(
                new Entry(new ItemStack(PItems.bloom))
                    .any(many(OreDictionary.getOres(kind), kind.equals("oreSmallIron") ? 4 : 1))
                    .any(java.util.Collections.singletonList(coal(1)))
                    .text(tr("nei.primordium.bloomery.how"), tr("nei.primordium.bloomery.how.2")));
        }
    }

    public static class BlastFurnacePage extends PrimHandler {

        public BlastFurnacePage() {
            super("blast_furnace", PBlocks.blastFurnace, PBlocks.crucible, PBlocks.bellows);
        }

        @Override
        protected void collect(List<Entry> list) {
            list.add(
                new Entry(Recipes.ingot(Metal.PIG_IRON)).any(many(OreDictionary.getOres("oreIron"), 1))
                    .any(java.util.Collections.singletonList(coal(1)))
                    .any(fluxes())
                    .any(java.util.Collections.singletonList(new ItemStack(PItems.tuyere)))
                    .text(tr("nei.primordium.blast_furnace.how"), tr("nei.primordium.blast_furnace.how.2")));
        }
    }

    public static class BarrelPage extends PrimHandler {

        public BarrelPage() {
            super("barrel", PBlocks.barrel);
        }

        @Override
        protected void collect(List<Entry> list) {
            for (Brewing.Recipe recipe : Brewing.RECIPES) {
                ItemStack input = new ItemStack(recipe.input, 1, recipe.meta);
                String time = recipe.isQuick() ? tr("gui.primordium.open")
                    : tr("nei.primordium.barrel.sealed", Math.round(recipe.time / 1200F));
                String name = recipe.from.getName() + (recipe.to == null ? "" : " > " + recipe.to.getName());
                list.add(
                    new Entry(
                        recipe.to == null ? recipe.output : ItemLiquid.stack(recipe.to),
                        ItemLiquid.stack(recipe.from),
                        input).text(name, recipe.amount + " mB, " + time));
            }
        }
    }

    public static class GrindingPage extends PrimHandler {

        public GrindingPage() {
            super("quern", PBlocks.quern, PItems.material.get("handstone"));
        }

        @Override
        protected void collect(List<Entry> list) {
            for (Grinding.Recipe recipe : Grinding.all()) list.add(new Entry(recipe.output).any(recipe.inputs));
        }
    }

    public static class WashingPage extends PrimHandler {

        public WashingPage() {
            super("washing", PItems.pan, PBlocks.sluice);
        }

        @Override
        protected void collect(List<Entry> list) {
            for (int roll = 0; roll < 100;) {
                ItemStack found = ItemPan.find(roll);
                int chance = 0;
                while (roll < 100 && ItemStack.areItemStacksEqual(found, ItemPan.find(roll))) {
                    chance++;
                    roll++;
                }
                if (found != null) list.add(
                    new Entry(found)
                        .any(java.util.Arrays.asList(new ItemStack(Blocks.gravel), new ItemStack(Blocks.sand)))
                        .text(tr("nei.primordium.washing.chance", chance), tr("nei.primordium.washing.how")));
            }
        }
    }
}
