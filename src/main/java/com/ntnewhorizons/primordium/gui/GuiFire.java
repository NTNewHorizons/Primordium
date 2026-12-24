package com.ntnewhorizons.primordium.gui;

import com.ntnewhorizons.primordium.tile.TileFirepit;

public class GuiFire extends GuiPrim {

    private static final int MAX = 1800;

    private final ContainerFire container;

    public GuiFire(ContainerFire container) {
        super(container);
        this.container = container;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        boolean pit = container.tile instanceof TileFirepit;
        title(tr(pit ? "tile.primordium.firepit.name" : "tile.primordium.forge.name"));
        if (inside(guiLeft + 8, guiTop + 18, 8, 54, mouseX, mouseY))
            drawCreativeTabHoveringText((int) container.tile.temp + " C", mouseX - guiLeft, mouseY - guiTop);
    }

    @Override
    protected void drawMachine(int x, int y, int mouseX, int mouseY) {
        float temp = container.tile.temp / MAX;
        bar(x + 8, y + 18, 8, 54, temp, temp > 0.6F ? 0xFFFFD040 : temp > 0.3F ? 0xFFFF7A20 : 0xFFB03020);
        float burn = container.tile.burnTotal <= 0 ? 0 : container.tile.burnLeft / (float) container.tile.burnTotal;
        if (container.tile instanceof TileFirepit) {
            bar(x + 68, y + 26, 6, 36, burn, 0xFFFF9030);
            drawRect(x + 112, y + 41, x + 130, y + 45, 0xFF8B8B8B);
            for (int i = 0; i < 6; i++) drawRect(x + 128 + i, y + 37 + i, x + 129 + i, y + 49 - i, 0xFF8B8B8B);
        } else {
            bar(x + 142, y + 53, 6, 18, burn, 0xFFFF9030);
        }
    }
}
