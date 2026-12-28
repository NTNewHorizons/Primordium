package com.ntnewhorizons.primordium.gui;

import net.minecraft.inventory.Slot;

import com.ntnewhorizons.primordium.tile.TileCampfire;
import com.ntnewhorizons.primordium.tile.TileForge;

public class GuiFire extends GuiPrim {

    private static final int BOTTOM = 76;
    private final ContainerFire container;
    private final TileCampfire campfire;
    /** Left edge of the thermometer's scale */
    private final int scale;

    public GuiFire(ContainerFire container) {
        super(container, getTexture(container));
        this.container = container;
        campfire = container.tile instanceof TileCampfire ? (TileCampfire) container.tile : null;
        scale = campfire == null ? 8 : 30;
    }

    private static String getTexture(ContainerFire container) {
        if (!(container.tile instanceof TileCampfire)) return "forge";
        return container.top == TileCampfire.POT ? "campfire_pot"
            : container.top == TileCampfire.GRILL ? "campfire_grill" : "campfire";
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        labels(tr(campfire == null ? "tile.primordium.forge.name" : "tile.primordium.campfire.name"));
        if (container.top == TileCampfire.POT) {
            if (campfire.boiled > 0) centered(tr("gui.primordium.boiling"), 118, 80, TEXT);
            if (campfire.liquid != null && over(121, 30, 41, 28, mouseX, mouseY))
                tip(campfire.liquid.getName() + " " + campfire.amount + " mB", mouseX, mouseY);
        }
        temperatureTip(scale, BOTTOM, container.tile.temp, mouseX, mouseY);
        if (campfire != null || mc.thePlayer.inventory.getItemStack() != null) return;
        for (int i = TileForge.MOLDS; i < container.tile.getSizeInventory(); i++) {
            Slot slot = container.getSlot(i);
            if (!slot.getHasStack() && over(slot.xDisplayPosition, slot.yDisplayPosition, 16, 16, mouseX, mouseY))
                tip(tr("gui.primordium.forge.mold"), mouseX, mouseY);
        }
    }

    @Override
    protected void drawMachine(int x, int y, int mouseX, int mouseY) {
        pointer(x + scale, y + BOTTOM, container.tile.temp);
        if (container.top != TileCampfire.POT) return;
        if (container.tile.temp > 0)
            for (int i = 0; i < 3; i++) drawTexturedModalRect(x + 121 + i * 15, y + 58, 192, 0, 13, 13);
        if (campfire.boiled > 0) {
            int height = (int) Math.ceil(campfire.boiled % 35 / 35F * 20);
            for (int left = 131; left <= 144; left += 13)
                drawTexturedModalRect(x + left, y + 30 - height, 193, 37 - height, 11, height);
        }
        if (campfire.liquid != null && campfire.amount > 0) fill(x + 133, y + 33, 20, 6, 1, campfire.liquid);
    }
}
