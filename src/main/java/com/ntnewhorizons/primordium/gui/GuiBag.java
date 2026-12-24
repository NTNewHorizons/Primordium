package com.ntnewhorizons.primordium.gui;

public class GuiBag extends GuiPrim {

    private final ContainerBag container;

    public GuiBag(ContainerBag container) {
        super(container);
        this.container = container;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        if (container.stack() != null) title(
            container.stack()
                .getDisplayName());
    }

    @Override
    protected void drawMachine(int x, int y, int mouseX, int mouseY) {}
}
