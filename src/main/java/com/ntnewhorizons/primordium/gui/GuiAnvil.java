package com.ntnewhorizons.primordium.gui;

import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;

import com.ntnewhorizons.primordium.recipe.AnvilRecipe;
import com.ntnewhorizons.primordium.tile.TileAnvil;

public class GuiAnvil extends GuiPrim {

    private static final String[] MOVES = { "light", "medium", "hard", "draw", "punch", "bend", "upset", "shrink" };
    private static final int[] BUTTON_X = { 53, 71, 53, 71, 89, 107, 89, 107 };
    private static final int[] BUTTON_Y = { 56, 56, 74, 74, 56, 56, 74, 74 };
    private static final int[] ICON_X = { 64, 80, 96, 112, 0, 16, 32, 48 };
    private static final int WELD_X = 21;
    private static final int PLAN_X = 137;
    private static final int SIDE_Y = 56;

    private final ContainerAnvil container;

    public GuiAnvil(ContainerAnvil container) {
        super(container, "anvil");
        this.container = container;
    }

    private static String ruleName(int rule) {
        return tr("move.primordium." + (rule == AnvilRecipe.HIT ? "hit" : MOVES[rule]));
    }

    private static boolean isDone(int rule, int move) {
        return move >= 0 && AnvilRecipe.fits(rule, move);
    }

    private String getProblem(AnvilRecipe recipe) {
        TileAnvil tile = container.tile;
        if (recipe == null) return tile.getPlans()
            .isEmpty() ? null : tr("gui.primordium.anvil.no_plan");
        if (recipe.tier > tile.getTier()) return tr("gui.primordium.anvil.tier");
        if (!TileAnvil.isHammer(tile.getStackInSlot(TileAnvil.HAMMER))) return tr("gui.primordium.anvil.hammer");
        return tile.isHotEnough(recipe) ? null : tr("gui.primordium.anvil.cold", recipe.workingTemp());
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        AnvilRecipe recipe = container.tile.getRecipe();
        String problem = getProblem(recipe);
        if (problem == null) fontRendererObj.drawString(tr("container.inventory"), 8, 114, TEXT);
        else centered(problem, 88, 114, WRONG);
        if (recipe != null) icon(recipe.output, PLAN_X + 1, SIDE_Y + 1);
        if (mc.thePlayer.inventory.getItemStack() != null) return;
        String text = null;
        for (int i = 0; i < 8; i++)
            if (over(BUTTON_X[i], BUTTON_Y[i], 16, 16, mouseX, mouseY)) text = tr("move.primordium." + MOVES[i]) + " "
                + (AnvilRecipe.MOVES[i] > 0 ? "+" : "")
                + AnvilRecipe.MOVES[i];
        if (over(WELD_X, SIDE_Y, 18, 18, mouseX, mouseY)) text = tr("gui.primordium.weld");
        if (over(PLAN_X, SIDE_Y, 18, 18, mouseX, mouseY))
            text = tr("gui.primordium.plan") + (recipe == null ? "" : "\n" + recipe.output.getDisplayName());
        if (recipe != null && over(59, 13, 20, 22, mouseX, mouseY))
            text = tr("gui.primordium.last", ruleName(recipe.last));
        if (recipe != null && over(78, 13, 20, 22, mouseX, mouseY))
            text = tr("gui.primordium.second_last", ruleName(recipe.second));
        if (text != null) tip(text, mouseX, mouseY);
    }

    private void drawRule(int x, int y, int rule, int frame, boolean done) {
        drawSmall(x + 5, y + 3, ICON_X[rule]);
        if (done) GL11.glColor4f(0, 0.6F, 0.2F, 1);
        else GL11.glColor4f(1, 0.4F, 0, 1);
        drawTexturedModalRect(x, y, 198, frame, 20, 22);
        GL11.glColor4f(1, 1, 1, 1);
    }

    /** A move's picture without its button */
    private void drawSmall(int x, int y, int u) {
        func_152125_a(x, y, u, 224, 16, 16, 10, 10, 256, 256);
    }

    @Override
    protected void drawMachine(int x, int y, int mouseX, int mouseY) {
        TileAnvil tile = container.tile;
        AnvilRecipe recipe = tile.getRecipe();
        for (int i = 0; i < 8; i++) drawTexturedModalRect(x + BUTTON_X[i], y + BUTTON_Y[i], ICON_X[i], 240, 16, 16);
        ItemStack input = tile.getStackInSlot(TileAnvil.INPUT);
        boolean welds = AnvilRecipe.weld(input, tile.getStackInSlot(TileAnvil.WELD)) != null;
        drawTexturedModalRect(x + WELD_X, y + SIDE_Y, 218, welds ? 0 : 18, 18, 18);
        drawTexturedModalRect(x + WELD_X + 1, y + SIDE_Y + 1, 236, 16, 16, 16);
        boolean plans = !tile.getPlans()
            .isEmpty();
        drawTexturedModalRect(x + PLAN_X, y + SIDE_Y, 218, plans ? 0 : 18, 18, 18);
        if (recipe == null) {
            drawTexturedModalRect(x + PLAN_X + 1, y + SIDE_Y + 1, 236, 0, 16, 16);
            return;
        }
        drawTexturedModalRect(x + 11 + tile.work, y + 104, 176, 0, 5, 5);
        drawTexturedModalRect(x + 11 + container.target, y + 98, 181, 0, 5, 5);
        drawRule(x + 59, y + 13, recipe.last, 0, isDone(recipe.last, tile.last));
        drawRule(x + 78, y + 13, recipe.second, 22, isDone(recipe.second, tile.second));
        if (tile.last >= 0) drawSmall(x + 102, y + 37, ICON_X[tile.last]);
        if (tile.second >= 0) drawSmall(x + 83, y + 37, ICON_X[tile.second]);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        for (int i = 0; i < 8; i++) if (over(BUTTON_X[i], BUTTON_Y[i], 16, 16, mouseX, mouseY)) button(i);
        if (over(WELD_X, SIDE_Y, 18, 18, mouseX, mouseY)) button(ContainerAnvil.WELD);
        if (over(PLAN_X, SIDE_Y, 18, 18, mouseX, mouseY) && !container.tile.getPlans()
            .isEmpty()) button(ContainerAnvil.PLAN);
    }
}
