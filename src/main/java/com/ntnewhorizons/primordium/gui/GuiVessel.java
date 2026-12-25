package com.ntnewhorizons.primordium.gui;

import java.util.Map;

import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.ItemVessel;

public class GuiVessel extends GuiPrim {

    private final ContainerVessel container;

    public GuiVessel(ContainerVessel container) {
        super(container, "vessel");
        this.container = container;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        labels(tr("item.primordium.vessel.name"));
        Map<Metal, Integer> parts = ItemVessel.getContents(container.preview());
        if (parts == null || parts.isEmpty()) return;
        Metal metal = Metal.mix(parts);
        int units = 0;
        for (int part : parts.values()) units += part;
        String text = metal == null ? tr("gui.primordium.wrong_mix")
            : tr("gui.primordium.units", metal.getName(), units + " / " + ItemVessel.MAX_UNITS);
        centered(text, 88, 62, metal == null || units > ItemVessel.MAX_UNITS ? WRONG : TEXT);
        int y = 24;
        for (Map.Entry<Metal, Integer> part : parts.entrySet()) {
            String name = part.getKey()
                .getName();
            fontRendererObj.drawString(name + " " + part.getValue() * 100 / units + "%", 112, y, TEXT);
            y += 10;
        }
    }
}
