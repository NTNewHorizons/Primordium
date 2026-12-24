package com.ntnewhorizons.primordium.gui;

import java.util.Map;

import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.ItemVessel;

public class GuiVessel extends GuiPrim {

    private final ContainerVessel container;

    public GuiVessel(ContainerVessel container) {
        super(container);
        this.container = container;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        title(tr("item.primordium.vessel.name"));
        Map<Metal, Integer> parts = ItemVessel.getContents(container.preview());
        if (parts == null || parts.isEmpty()) return;
        Metal metal = Metal.mix(parts);
        int units = 0;
        for (int part : parts.values()) units += part;
        String text = metal == null ? tr("gui.primordium.wrong_mix") : metal.getName() + ": " + units;
        fontRendererObj
            .drawString(text, (xSize - fontRendererObj.getStringWidth(text)) / 2, 62, metal == null ? 0xAA0000 : TEXT);
        int y = 22;
        for (Map.Entry<Metal, Integer> part : parts.entrySet()) {
            fontRendererObj.drawString(
                part.getKey()
                    .getName() + " "
                    + part.getValue() * 100 / units
                    + "%",
                112,
                y,
                TEXT);
            y += 10;
        }
    }

    @Override
    protected void drawMachine(int x, int y, int mouseX, int mouseY) {}
}
