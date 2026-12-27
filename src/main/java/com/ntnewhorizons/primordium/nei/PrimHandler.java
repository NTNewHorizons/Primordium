package com.ntnewhorizons.primordium.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.ntnewhorizons.primordium.gui.GuiKnapping;
import com.ntnewhorizons.primordium.recipe.Knapping;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** One page per way of making things. A recipe is some inputs, an output and a few lines of text. */
public abstract class PrimHandler extends TemplateRecipeHandler {

    private static final ResourceLocation ICONS = new ResourceLocation("primordium", "textures/gui/nei.png");
    private static final ResourceLocation SLOT = new ResourceLocation("primordium", "textures/gui/vessel.png");
    private static final int ROW = 20;
    private static final int KNAP_ROW = 33;

    private final String id;
    private final Object[] stations;
    private List<Entry> entries;

    protected PrimHandler(String id, Object... stations) {
        this.id = id;
        this.stations = stations;
        loadTransferRects();
    }

    protected static class Entry {

        /** Each is a list of stacks that all do */
        final List<List<ItemStack>> inputs = new ArrayList<>();
        final ItemStack output;
        String[] lines = new String[0];
        Knapping.Recipe shape;

        Entry(ItemStack output, ItemStack... inputs) {
            this.output = output;
            for (ItemStack input : inputs) this.inputs.add(Collections.singletonList(input));
        }

        Entry any(List<ItemStack> options) {
            inputs.add(options);
            return this;
        }

        Entry text(String... lines) {
            this.lines = lines;
            return this;
        }
    }

    protected abstract void collect(List<Entry> list);

    /** What it is made in, NEI shows it on the left */
    public List<ItemStack> stations() {
        List<ItemStack> list = new ArrayList<>();
        for (Object station : stations) list.add(
            station instanceof ItemStack ? (ItemStack) station
                : station instanceof Block ? new ItemStack((Block) station) : new ItemStack((Item) station));
        return list;
    }

    private List<Entry> entries() {
        if (entries == null) {
            entries = new ArrayList<>();
            collect(entries);
        }
        return entries;
    }

    protected static String tr(String key, Object... args) {
        return StatCollector.translateToLocalFormatted(key, args);
    }

    private class Cached extends CachedRecipe {

        private final Entry entry;
        private final List<PositionedStack> inputs = new ArrayList<>();
        private final PositionedStack output;

        Cached(Entry entry) {
            this.entry = entry;
            int y = entry.shape == null ? ROW : KNAP_ROW;
            int left = entry.shape == null ? 98 - entry.inputs.size() * 18 : 4;
            for (int i = 0; i < entry.inputs.size(); i++)
                inputs.add(new PositionedStack(entry.inputs.get(i), left + i * 18, y));
            output = new PositionedStack(entry.output, 138, y);
        }

        @Override
        public List<PositionedStack> getIngredients() {
            return getCycledIngredients(cycleticks / 20, inputs);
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
        for (Entry entry : entries()) if (takes(entry, ingredient)) arecipes.add(new Cached(entry));
    }

    private static boolean takes(Entry entry, ItemStack ingredient) {
        for (List<ItemStack> options : entry.inputs) for (ItemStack option : options)
            if (NEIServerUtils.areStacksSameTypeCrafting(option, ingredient)) return true;
        return false;
    }

    @Override
    public void loadTransferRects() {
        // NEI's constructor calls this before there is an id
        if (id == null) return;
        int y = id.equals("knapping") ? KNAP_ROW : ROW;
        transferRects.add(new RecipeTransferRect(new Rectangle(106, y, 22, 16), getOverlayIdentifier()));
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
        return ICONS.toString();
    }

    @Override
    public int recipiesPerPage() {
        return 2;
    }

    private static void slot(PositionedStack stack) {
        Gui.func_146110_a(stack.relx - 1, stack.rely - 1, 70, 22, 18, 18, 256, 256);
    }

    @Override
    public void drawBackground(int recipe) {
        Cached cached = (Cached) arecipes.get(recipe);
        GL11.glColor4f(1, 1, 1, 1);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(SLOT);
        for (PositionedStack stack : cached.inputs) slot(stack);
        slot(cached.output);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(ICONS);
        Gui.func_146110_a(106, cached.output.rely, 0, 14, 22, 16, 256, 256);
        if (cached.entry.shape != null)
            GuiKnapping.drawPieces(cached.entry.shape.material, cached.entry.shape.drawn, 23, 1);
        GL11.glColor4f(1, 1, 1, 1);
    }

    @Override
    public void drawForeground(int recipe) {
        String[] lines = ((Cached) arecipes.get(recipe)).entry.lines;
        int y = 4;
        for (int i = 0; i < lines.length; i++) {
            net.minecraft.client.gui.FontRenderer font = Minecraft.getMinecraft().fontRenderer;
            font.drawString(lines[i], 83 - font.getStringWidth(lines[i]) / 2, y, 0x404040);
            y = i == 0 ? 42 : y + 10;
        }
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
}
