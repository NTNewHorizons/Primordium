package com.ntnewhorizons.primordium.gui;

import java.util.ArrayList;
import java.util.List;

public class GuiMachine extends GuiPrim {

    private final ContainerMachine container;

    public GuiMachine(ContainerMachine container) {
        super(container);
        this.container = container;
        ySize = container.tile.getGuiHeight() + 82;
    }

    private int buttonX(int i) {
        return xSize - 50 - i % 2 * 48;
    }

    private int buttonY(int i) {
        return container.tile.getGuiHeight() - 18 - i / 2 * 16;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        title(tr(container.tile.getInventoryName()));
        List<String> lines = new ArrayList<>();
        container.tile.addLines(lines);
        int y = 18;
        for (String line : lines) {
            fontRendererObj.drawString(line, xSize - 8 - fontRendererObj.getStringWidth(line), y, TEXT);
            y += 10;
        }
        String[] buttons = container.tile.getButtons();
        for (int i = 0; i < buttons.length; i++) {
            String text = tr("button.primordium." + buttons[i]);
            fontRendererObj
                .drawString(text, buttonX(i) + (44 - fontRendererObj.getStringWidth(text)) / 2, buttonY(i) + 3, TEXT);
        }
    }

    @Override
    protected void drawMachine(int x, int y, int mouseX, int mouseY) {
        for (int i = 0; i < container.tile.getButtons().length; i++) {
            boolean hover = inside(x + buttonX(i), y + buttonY(i), 44, 14, mouseX, mouseY);
            bevel(x + buttonX(i), y + buttonY(i), 44, 14, hover ? 0xFFD8D8E8 : 0xFFB0B0B0, 0xFFFFFFFF, 0xFF555555);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        for (int i = 0; i < container.tile.getButtons().length; i++)
            if (inside(guiLeft + buttonX(i), guiTop + buttonY(i), 44, 14, mouseX, mouseY)) button(i);
    }
}
