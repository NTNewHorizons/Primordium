package com.ntnewhorizons.primordium.nei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.gui.GuiKnapping;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.ItemPart;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.mech.TileWorker;
import com.ntnewhorizons.primordium.recipe.AnvilRecipe;
import com.ntnewhorizons.primordium.recipe.Brewing;
import com.ntnewhorizons.primordium.recipe.Firing;
import com.ntnewhorizons.primordium.recipe.Knapping;
import com.ntnewhorizons.primordium.recipe.Recipes;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** One page per way of making things. A recipe is some inputs, an output and a few lines of text. */
public abstract class PrimHandler extends TemplateRecipeHandler {

    private final String id;
    private List<Entry> entries;

    protected PrimHandler(String id) {
        this.id = id;
    }

    protected static class Entry {

        final List<ItemStack> inputs = new ArrayList<>();
        final ItemStack output;
        String[] lines = new String[0];
        Knapping.Recipe shape;

        Entry(ItemStack output, ItemStack... inputs) {
            this.output = output;
            for (ItemStack input : inputs) if (input != null) this.inputs.add(input);
        }

        Entry text(String... lines) {
            this.lines = lines;
            return this;
        }
    }

    protected abstract void collect(List<Entry> list);

    private List<Entry> entries() {
        if (entries == null) {
            entries = new ArrayList<>();
            collect(entries);
        }
        return entries;
    }

    private static String tr(String key, Object... args) {
        return StatCollector.translateToLocalFormatted(key, args);
    }

    private class Cached extends CachedRecipe {

        private final Entry entry;
        private final List<PositionedStack> inputs = new ArrayList<>();
        private final PositionedStack output;

        Cached(Entry entry) {
            this.entry = entry;
            int left = entry.shape == null ? 12 : 82;
            for (int i = 0; i < entry.inputs.size(); i++)
                inputs.add(new PositionedStack(entry.inputs.get(i), left + i * 20, 24));
            output = new PositionedStack(entry.output, 134, 24);
        }

        @Override
        public List<PositionedStack> getIngredients() {
            return inputs;
        }

        @Override
        public PositionedStack getResult() {
            return output;
        }
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        for (Entry entry : entries())
            if (NEIServerUtils.areStacksSameTypeCrafting(entry.output, result)) arecipes.add(new Cached(entry));
    }

    @Override
    public void loadCraftingRecipes(String output, Object... results) {
        if (output.equals(getOverlayIdentifier())) for (Entry entry : entries()) arecipes.add(new Cached(entry));
        else super.loadCraftingRecipes(output, results);
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        for (Entry entry : entries())
            for (ItemStack input : entry.inputs) if (NEIServerUtils.areStacksSameTypeCrafting(input, ingredient)) {
                arecipes.add(new Cached(entry));
                break;
            }
    }

    @Override
    public void loadTransferRects() {
        transferRects.add(new RecipeTransferRect(new java.awt.Rectangle(108, 24, 20, 16), getOverlayIdentifier()));
    }

    @Override
    public String getOverlayIdentifier() {
        return "primordium." + id;
    }

    @Override
    public String getRecipeName() {
        return tr("nei.primordium." + id);
    }

    @Override
    public String getGuiTexture() {
        return "textures/gui/container/crafting_table.png";
    }

    @Override
    public int recipiesPerPage() {
        return 2;
    }

    private static void slot(int x, int y) {
        Gui.drawRect(x - 1, y - 1, x + 17, y + 17, 0xFF8B8B8B);
        Gui.drawRect(x - 1, y - 1, x + 17, y, 0xFF373737);
        Gui.drawRect(x - 1, y - 1, x, y + 17, 0xFF373737);
    }

    @Override
    public void drawBackground(int recipe) {
        Cached cached = (Cached) arecipes.get(recipe);
        for (PositionedStack stack : cached.inputs) slot(stack.relx, stack.rely);
        slot(cached.output.relx, cached.output.rely);
        Gui.drawRect(110, 30, 122, 34, 0xFF8B8B8B);
        for (int i = 0; i < 6; i++) Gui.drawRect(120 + i, 26 + i, 121 + i, 38 - i, 0xFF8B8B8B);
        if (cached.entry.shape != null) drawShape(cached.entry.shape);
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static void drawShape(Knapping.Recipe shape) {
        IIcon icon = GuiKnapping.getIcon(shape.material);
        for (int i = 0; i < 25; i++) {
            int x = 10 + i % 5 * 12;
            int y = 2 + i / 5 * 12;
            if ((shape.drawn & 1 << i) == 0) {
                Gui.drawRect(x, y, x + 11, y + 11, 0xFF5A5A5A);
                continue;
            }
            GL11.glColor4f(1, 1, 1, 1);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(TextureMap.locationBlocksTexture);
            Tessellator t = Tessellator.instance;
            t.startDrawingQuads();
            t.addVertexWithUV(x, y + 11, 0, icon.getMinU(), icon.getMaxV());
            t.addVertexWithUV(x + 11, y + 11, 0, icon.getMaxU(), icon.getMaxV());
            t.addVertexWithUV(x + 11, y, 0, icon.getMaxU(), icon.getMinV());
            t.addVertexWithUV(x, y, 0, icon.getMinU(), icon.getMinV());
            t.draw();
        }
    }

    @Override
    public void drawForeground(int recipe) {
        String[] lines = ((Cached) arecipes.get(recipe)).entry.lines;
        for (int i = 0; i < lines.length; i++)
            Minecraft.getMinecraft().fontRenderer.drawString(lines[i], 12, i == 0 ? 8 : 34 + i * 11, 0x404040);
    }

    /** A handler makes a copy of itself for every search */
    @Override
    public TemplateRecipeHandler newInstance() {
        try {
            return getClass().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    public static PrimHandler[] all() {
        return new PrimHandler[] { new KnappingPage(), new KilnPage(), new AnvilPage(), new AlloyPage(),
            new BarrelPage(), new GrindingPage(), new WeavingPage(), new CastingPage() };
    }

    public static class KnappingPage extends PrimHandler {

        public KnappingPage() {
            super("knapping");
        }

        @Override
        protected void collect(List<Entry> list) {
            for (Knapping.Recipe recipe : Knapping.RECIPES) {
                ItemStack input;
                switch (recipe.material) {
                    case ROCK:
                        input = new ItemStack(PItems.rock);
                        break;
                    case CLAY:
                        input = new ItemStack(Items.clay_ball);
                        break;
                    case FIRE_CLAY:
                        input = new ItemStack(PItems.fireClay);
                        break;
                    case LEATHER:
                        input = new ItemStack(Items.leather);
                        break;
                    default:
                        input = new ItemStack(PItems.straw);
                }
                input.stackSize = recipe.material.used;
                Entry entry = new Entry(recipe.output, input);
                entry.shape = recipe;
                list.add(entry);
            }
        }
    }

    public static class KilnPage extends PrimHandler {

        public KilnPage() {
            super("pit_kiln");
        }

        @Override
        protected void collect(List<Entry> list) {
            for (Map.Entry<String, ItemStack> fired : Firing.FIRED.entrySet()) list.add(
                new Entry(
                    fired.getValue(),
                    PItems.unfired.stack(fired.getKey(), 1),
                    new ItemStack(PItems.straw, 8),
                    new ItemStack(net.minecraft.init.Blocks.log, 8)).text(tr("nei.primordium.pit_kiln.how")));
        }
    }

    public static class AnvilPage extends PrimHandler {

        public AnvilPage() {
            super("anvil");
        }

        static ItemStack input(Metal metal, String kind, int count) {
            if (kind.equals("bloom")) return new ItemStack(PItems.bloom);
            if (kind.equals("ingot")) {
                ItemStack ingot = Recipes.ingot(metal);
                ingot.stackSize = count;
                return ingot;
            }
            for (ItemPart part : PItems.parts.values()) if (part.kind.id()
                .equals(kind)) return new ItemStack(part, count, metal.ordinal());
            return null;
        }

        @Override
        protected void collect(List<Entry> list) {
            for (AnvilRecipe recipe : AnvilRecipe.RECIPES) list.add(
                new Entry(recipe.output, input(recipe.metal, recipe.input, recipe.count)).text(
                    tr("nei.primordium.anvil.tier", recipe.tier),
                    tr("gui.primordium.anvil.cold", recipe.workingTemp())));
            for (Metal metal : Metal.values()) {
                if (!ItemPart.exists(metal)) continue;
                for (String kind : new String[] { "ingot", "sheet" }) {
                    ItemStack half = input(metal, kind, 1);
                    list.add(
                        new Entry(
                            AnvilRecipe.weld(half, half),
                            half,
                            half.copy(),
                            new ItemStack(PItems.material.get("flux"))).text(
                                tr("nei.primordium.anvil.weld"),
                                tr("gui.primordium.anvil.cold", metal.melting * 3 / 4)));
                }
            }
        }
    }

    public static class AlloyPage extends PrimHandler {

        public AlloyPage() {
            super("alloy");
        }

        @Override
        protected void collect(List<Entry> list) {
            for (Object[] alloy : Metal.alloys()) {
                List<ItemStack> inputs = new ArrayList<>();
                StringBuilder text = new StringBuilder();
                for (int i = 1; i < alloy.length; i += 3) {
                    ItemStack ingot = Recipes.ingot((Metal) alloy[i]);
                    if (ingot != null) inputs.add(ingot);
                    text.append(i > 1 ? " : " : "")
                        .append(alloy[i + 1])
                        .append('-')
                        .append(alloy[i + 2])
                        .append('%');
                }
                list.add(
                    new Entry(Recipes.ingot((Metal) alloy[0]), inputs.toArray(new ItemStack[0]))
                        .text(tr("nei.primordium.alloy.how"), text.toString()));
            }
        }
    }

    public static class CastingPage extends PrimHandler {

        public CastingPage() {
            super("casting");
        }

        @Override
        protected void collect(List<Entry> list) {
            for (int i = 1; i <= com.ntnewhorizons.primordium.item.ToolType.values().length; i++)
                for (Metal metal : new Metal[] { Metal.COPPER, Metal.BRONZE, Metal.BLACK_BRONZE }) {
                    ItemStack mold = new ItemStack(PItems.mold, 1, i);
                    int units = com.ntnewhorizons.primordium.item.ItemMold.units(mold);
                    list.add(
                        new Entry(
                            com.ntnewhorizons.primordium.item.ItemMold
                                .result(com.ntnewhorizons.primordium.item.ItemMold.fill(mold, metal, 100)),
                            mold,
                            new ItemStack(PItems.vessel)).text(metal.getName() + ": " + units, metal.melting + " C"));
                }
        }
    }

    public static class BarrelPage extends PrimHandler {

        public BarrelPage() {
            super("barrel");
        }

        @Override
        protected void collect(List<Entry> list) {
            for (Brewing.Recipe recipe : Brewing.RECIPES) {
                ItemStack input = new ItemStack(recipe.input, 1, recipe.meta);
                String time = recipe.time <= 200 ? tr("gui.primordium.open")
                    : tr("nei.primordium.barrel.sealed", recipe.time / 1200);
                if (recipe.to == null) list.add(
                    new Entry(recipe.output, input).text(recipe.from.getName() + " " + recipe.amount + " mB", time));
                else list.add(
                    new Entry(new ItemStack(PBlocks.barrel), input).text(
                        recipe.from.getName() + " > " + recipe.to.getName(),
                        tr("nei.primordium.barrel.per", recipe.amount),
                        time));
            }
        }
    }

    public static class GrindingPage extends PrimHandler {

        public GrindingPage() {
            super("quern");
        }

        @Override
        protected void collect(List<Entry> list) {
            for (TileWorker.Work work : TileWorker.GRINDING) list.add(new Entry(work.output, work.input));
        }
    }

    public static class WeavingPage extends PrimHandler {

        public WeavingPage() {
            super("loom");
        }

        @Override
        protected void collect(List<Entry> list) {
            for (TileWorker.Work work : TileWorker.WEAVING) list.add(new Entry(work.output, work.input));
        }
    }
}
