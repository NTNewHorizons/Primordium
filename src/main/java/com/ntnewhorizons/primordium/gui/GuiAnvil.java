package com.ntnewhorizons.primordium.gui;

import java.util.Arrays;

import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.ntnewhorizons.primordium.recipe.AnvilRecipe;
import com.ntnewhorizons.primordium.tile.TileAnvil;

public class GuiAnvil extends GuiPrim {

    private static final String[] MOVES = { "light", "medium", "hard", "draw", "punch", "bend", "upset", "shrink" };
    private static final int BAR = 15;
    private static final int WELD_X = 139;
    private static final int WELD_WIDTH = 36;

    private final ContainerAnvil container;

    public GuiAnvil(ContainerAnvil container) {
        super(container);
        this.container = container;
        ySize = 204;
    }

    private static int buttonX(int move) {
        return 36 + move % 4 * 26;
    }

    private static int buttonY(int move) {
        return 66 + move / 4 * 16;
    }

    private static String ruleName(int rule) {
        return tr("move.primordium." + (rule == AnvilRecipe.HIT ? "hit" : MOVES[rule]));
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        TileAnvil tile = container.tile;
        AnvilRecipe recipe = tile.getRecipe();
        title(recipe == null ? tr("gui.primordium.anvil") : recipe.output.getDisplayName());

        for (int i = 0; i < 8; i++) {
            String text = (AnvilRecipe.MOVES[i] > 0 ? "+" : "") + AnvilRecipe.MOVES[i];
            fontRendererObj.drawString(
                text,
                buttonX(i) + (24 - fontRendererObj.getStringWidth(text)) / 2,
                buttonY(i) + 3,
                AnvilRecipe.MOVES[i] > 0 ? 0x206020 : 0x802020);
        }
        String weld = tr("gui.primordium.weld");
        fontRendererObj.drawString(weld, WELD_X + (WELD_WIDTH - fontRendererObj.getStringWidth(weld)) / 2, 83, TEXT);
        fontRendererObj.drawString("<", 61, 26, TEXT);
        fontRendererObj.drawString(">", 111, 26, TEXT);

        if (recipe != null) {
            RenderHelper.enableGUIStandardItemLighting();
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            itemRender.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), recipe.output, 80, 21);
            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(GL11.GL_LIGHTING);

            String problem = null;
            if (recipe.tier > tile.getTier()) problem = "gui.primordium.anvil.tier";
            else if (!tile.isHotEnough(recipe)) problem = "gui.primordium.anvil.cold";
            else if (!TileAnvil.isHammer(tile.getStackInSlot(TileAnvil.HAMMER)))
                problem = "gui.primordium.anvil.hammer";
            String text = problem == null
                ? tr("gui.primordium.anvil.rule", ruleName(recipe.second), ruleName(recipe.last))
                : tr(problem, recipe.workingTemp());
            boolean done = AnvilRecipe.fits(recipe.last, tile.last) && AnvilRecipe.fits(recipe.second, tile.second);
            fontRendererObj.drawString(
                text,
                (xSize - fontRendererObj.getStringWidth(text)) / 2,
                44,
                problem != null ? 0xAA0000 : done ? 0x206020 : TEXT);
        }

        ItemStack held = mc.thePlayer.inventory.getItemStack();
        for (int i = 0; i < 8; i++) {
            if (held == null && inside(guiLeft + buttonX(i), guiTop + buttonY(i), 24, 14, mouseX, mouseY)) {
                drawHoveringText(
                    Arrays.asList(tr("move.primordium." + MOVES[i])),
                    mouseX - guiLeft,
                    mouseY - guiTop,
                    fontRendererObj);
            }
        }
    }

    @Override
    protected void drawMachine(int x, int y, int mouseX, int mouseY) {
        for (int i = 0; i < 8; i++) {
            boolean hover = inside(x + buttonX(i), y + buttonY(i), 24, 14, mouseX, mouseY);
            bevel(x + buttonX(i), y + buttonY(i), 24, 14, hover ? 0xFFD8D8E8 : 0xFFB0B0B0, 0xFFFFFFFF, 0xFF555555);
        }
        bevel(
            x + WELD_X,
            y + 80,
            WELD_WIDTH,
            13,
            inside(x + WELD_X, y + 80, WELD_WIDTH, 13, mouseX, mouseY) ? 0xFFD8D8E8 : 0xFFB0B0B0,
            0xFFFFFFFF,
            0xFF555555);
        bevel(x + 58, y + 22, 12, 15, 0xFFB0B0B0, 0xFFFFFFFF, 0xFF555555);
        bevel(x + 108, y + 22, 12, 15, 0xFFB0B0B0, 0xFFFFFFFF, 0xFF555555);

        bevel(x + BAR - 1, y + 101, AnvilRecipe.LIMIT + 3, 14, 0xFF6A6A6A, 0xFF373737, 0xFFFFFFFF);
        if (container.tile.getRecipe() == null) return;
        int target = x + BAR + container.target;
        drawRect(target - 1, y + 102, target + 2, y + 107, 0xFFE04030);
        int work = x + BAR + container.tile.work;
        drawRect(work - 1, y + 108, work + 2, y + 114, 0xFF40E040);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        for (int i = 0; i < 8; i++)
            if (inside(guiLeft + buttonX(i), guiTop + buttonY(i), 24, 14, mouseX, mouseY)) button(i);
        if (inside(guiLeft + WELD_X, guiTop + 80, WELD_WIDTH, 13, mouseX, mouseY)) button(ContainerAnvil.WELD);
        if (inside(guiLeft + 58, guiTop + 22, 12, 15, mouseX, mouseY)) button(ContainerAnvil.PREVIOUS);
        if (inside(guiLeft + 108, guiTop + 22, 12, 15, mouseX, mouseY)) button(ContainerAnvil.NEXT);
    }
}
