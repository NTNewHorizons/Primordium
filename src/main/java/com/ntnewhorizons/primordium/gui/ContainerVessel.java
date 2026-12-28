package com.ntnewhorizons.primordium.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.item.ItemVessel;

public class ContainerVessel extends ContainerPrim {

    private final int held;
    private boolean loading;
    private final InventoryBasic inv = new InventoryBasic("vessel", false, ItemVessel.SLOTS) {

        @Override
        public void markDirty() {
            super.markDirty();
            save();
        }
    };

    public ContainerVessel(EntityPlayer player) {
        super(player);
        held = player.inventory.currentItem;
        loading = true;
        if (vessel() != null) {
            ItemStack[] items = ItemVessel.getItems(vessel());
            for (int i = 0; i < items.length; i++) inv.setInventorySlotContents(i, items[i]);
        }
        loading = false;
        for (int i = 0; i < ItemVessel.SLOTS; i++)
            addSlotToContainer(new Slot(inv, i, 71 + (i & 1) * 18, 23 + (i >> 1) * 18) {

                @Override
                public boolean isItemValid(ItemStack stack) {
                    return !(stack.getItem() instanceof ItemVessel);
                }
            });
        addPlayerSlots(84, true);
    }

    public ItemStack vessel() {
        ItemStack stack = player.inventory.mainInventory[held];
        return stack != null && stack.getItem() instanceof ItemVessel ? stack : null;
    }

    private void save() {
        if (loading || player.worldObj.isRemote || vessel() == null) return;
        ItemStack[] items = new ItemStack[ItemVessel.SLOTS];
        for (int i = 0; i < items.length; i++) items[i] = inv.getStackInSlot(i);
        ItemVessel.setItems(vessel(), items);
    }

    /** The client doesn't get the vessel's tag right away, so the preview reads the slots */
    public ItemStack preview() {
        ItemStack copy = new ItemStack(com.ntnewhorizons.primordium.item.PItems.vessel);
        ItemStack[] items = new ItemStack[ItemVessel.SLOTS];
        for (int i = 0; i < items.length; i++) items[i] = ((Slot) inventorySlots.get(i)).getStack();
        ItemVessel.setItems(copy, items);
        if (vessel() != null) ItemVessel.setMetal(copy, ItemVessel.getMetal(vessel()), ItemVessel.getUnits(vessel()));
        return copy;
    }

    @Override
    public void detectAndSendChanges() {
        save();
        super.detectAndSendChanges();
    }

    @Override
    protected int lockedHotbar() {
        return held;
    }

    @Override
    public boolean canInteractWith(EntityPlayer user) {
        return vessel() != null;
    }
}
