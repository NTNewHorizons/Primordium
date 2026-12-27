package com.ntnewhorizons.primordium.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.tile.TileMachine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ContainerMachine extends ContainerPrim {

    public final TileMachine tile;
    private final int[] sent;

    public ContainerMachine(EntityPlayer player, final TileMachine tile) {
        super(player);
        this.tile = tile;
        this.sent = new int[tile.fields.length];
        java.util.Arrays.fill(sent, Integer.MIN_VALUE);
        int[][] layout = tile.getLayout();
        for (int i = 0; i < layout.length; i++) {
            final int slot = i;
            addSlotToContainer(new Slot(tile, i, layout[i][0], layout[i][1]) {

                @Override
                public boolean isItemValid(ItemStack stack) {
                    return !tile.isOutput(slot) && tile.isItemValidForSlot(slot, stack);
                }

                @Override
                public int getSlotStackLimit() {
                    return tile.getSlotLimit(slot);
                }
            });
        }
        addPlayerSlots(tile.getGuiHeight(), false);
        tile.openInventory();
    }

    @Override
    public boolean enchantItem(EntityPlayer user, int button) {
        if (button < 0 || button >= tile.getButtons()) return false;
        tile.press(button, user);
        detectAndSendChanges();
        return true;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        // a double click runs this on the client too, where the tile knows nothing
        if (player.worldObj.isRemote) return;
        tile.refreshFields();
        for (int i = 0; i < sent.length; i++) {
            if (tile.fields[i] == sent[i]) continue;
            for (Object crafter : crafters) ((ICrafting) crafter).sendProgressBarUpdate(this, i, tile.fields[i]);
            sent[i] = tile.fields[i];
        }
    }

    @Override
    public void addCraftingToCrafters(ICrafting crafter) {
        super.addCraftingToCrafters(crafter);
        java.util.Arrays.fill(sent, Integer.MIN_VALUE);
        detectAndSendChanges();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int value) {
        tile.fields[id] = (short) value;
    }

    @Override
    public void onContainerClosed(EntityPlayer user) {
        super.onContainerClosed(user);
        tile.closeInventory();
    }

    @Override
    public boolean canInteractWith(EntityPlayer user) {
        return tile.isUseableByPlayer(user);
    }
}
