package com.ntnewhorizons.primordium.gui;

import net.minecraft.entity.player.EntityPlayer;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.tile.TileAnvil;

/** Button numbers are the plans for what lies on the anvil */
public class ContainerAnvilPlan extends ContainerPrim {

    public final TileAnvil tile;

    public ContainerAnvilPlan(EntityPlayer player, TileAnvil tile) {
        super(player);
        this.tile = tile;
        addPlayerSlots(84, false);
    }

    @Override
    public boolean enchantItem(EntityPlayer user, int button) {
        if (button < 0 || button >= tile.getPlans()
            .size()) return false;
        tile.setPlan(button);
        user.openGui(Primordium.instance, GuiHandler.ANVIL, tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord);
        return true;
    }

    @Override
    public boolean canInteractWith(EntityPlayer user) {
        return tile.isUseableByPlayer(user);
    }
}
