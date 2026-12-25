package com.ntnewhorizons.primordium.gui;

import java.util.List;

import com.ntnewhorizons.primordium.recipe.AnvilRecipe;

/** What the piece on the anvil can become */
public class GuiAnvilPlan extends GuiPrim {

    private static final int PAGE = 18;
    private final List<AnvilRecipe> plans;
    private int page;

    public GuiAnvilPlan(ContainerAnvilPlan container) {
        super(container, "anvil_plan");
        plans = container.tile.getPlans();
    }

    private int end() {
        return Math.min(plans.size(), (page + 1) * PAGE);
    }

    private static int plateX(int i) {
        return 7 + i % PAGE % 9 * 18;
    }

    private static int plateY(int i) {
        return 17 + i % PAGE / 9 * 18;
    }

    private int at(int mouseX, int mouseY) {
        for (int i = page * PAGE; i < end(); i++) if (over(plateX(i), plateY(i), 18, 18, mouseX, mouseY)) return i;
        return -1;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        labels(tr("gui.primordium.plan"));
        for (int i = page * PAGE; i < end(); i++) icon(plans.get(i).output, plateX(i) + 1, plateY(i) + 1);
        int hovered = at(mouseX, mouseY);
        if (hovered < 0) return;
        AnvilRecipe plan = plans.get(hovered);
        String text = plan.output.getDisplayName() + "\n" + tr("nei.primordium.anvil.tier", plan.tier);
        if (plan.count > 1) text += "\n" + tr("gui.primordium.needs", plan.count);
        tip(text, mouseX, mouseY);
    }

    @Override
    protected void drawMachine(int x, int y, int mouseX, int mouseY) {
        for (int i = page * PAGE; i < end(); i++) drawTexturedModalRect(x + plateX(i), y + plateY(i), 176, 0, 18, 18);
        if (page > 0) drawTexturedModalRect(x + 7, y + 56, 202, 3, 9, 12);
        if (end() < plans.size()) drawTexturedModalRect(x + 160, y + 56, 211, 3, 9, 12);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        int plan = at(mouseX, mouseY);
        if (plan >= 0) button(plan);
        else if (page > 0 && over(7, 56, 9, 12, mouseX, mouseY)) page--;
        else if (end() < plans.size() && over(160, 56, 9, 12, mouseX, mouseY)) page++;
    }
}
