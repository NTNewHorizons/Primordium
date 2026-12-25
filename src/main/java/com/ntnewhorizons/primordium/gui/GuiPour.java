package com.ntnewhorizons.primordium.gui;

import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.ItemVessel;

public class GuiPour extends GuiPrim {

    private final ContainerPour container;

    public GuiPour(ContainerPour container) {
        super(container, "pour");
        this.container = container;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        labels(tr("item.primordium.vessel.name"));
        ItemStack vessel = container.vessel();
        Metal metal = vessel == null ? null : ItemVessel.getMetal(vessel);
        if (metal == null) return;
        centered(tr("gui.primordium.units", metal.getName(), ItemVessel.getUnits(vessel)), 88, 20, TEXT);
        boolean liquid = ItemVessel.isLiquid(vessel);
        String state = liquid ? (int) ItemHeat.get(vessel) + " C" : tr("tip.primordium.solid");
        centered(state, 88, 56, liquid ? TEXT : WRONG);
    }
}
