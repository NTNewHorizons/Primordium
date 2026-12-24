package com.ntnewhorizons.primordium.gui;

import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.ItemVessel;

public class GuiPour extends GuiPrim {

    private final ContainerPour container;

    public GuiPour(ContainerPour container) {
        super(container);
        this.container = container;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        title(tr("gui.primordium.pour"));
        ItemStack vessel = container.vessel();
        Metal metal = vessel == null ? null : ItemVessel.getMetal(vessel);
        if (metal == null) return;
        String text = metal.getName() + ": " + ItemVessel.getUnits(vessel);
        fontRendererObj.drawString(text, (xSize - fontRendererObj.getStringWidth(text)) / 2, 20, TEXT);
        String state = ItemVessel.isLiquid(vessel) ? (int) ItemHeat.get(vessel) + " C" : tr("tip.primordium.solid");
        fontRendererObj.drawString(
            state,
            (xSize - fontRendererObj.getStringWidth(state)) / 2,
            62,
            ItemVessel.isLiquid(vessel) ? TEXT : 0xAA0000);
    }

    @Override
    protected void drawMachine(int x, int y, int mouseX, int mouseY) {
        drawRect(x + 70, y + 40, x + 102, y + 44, 0xFF8B8B8B);
        for (int i = 0; i < 6; i++) drawRect(x + 100 + i, y + 36 + i, x + 101 + i, y + 48 - i, 0xFF8B8B8B);
    }
}
