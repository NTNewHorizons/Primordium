package com.ntnewhorizons.primordium.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.item.ItemBag;

public class ContainerBag extends ContainerPrim {

    private final int held;
    private final ItemBag bag;
    private final InventoryBasic inv;

    public ContainerBag(EntityPlayer player) {
        super(player);
        held = player.inventory.currentItem;
        bag = (ItemBag) player.getHeldItem()
            .getItem();
        inv = new InventoryBasic("bag", false, bag.slots);
        ItemStack[] items = bag.getItems(player.getHeldItem());
        int columns = bag.slots > 9 ? 9 : bag.slots > 4 ? bag.slots / 2 : 2;
        for (int i = 0; i < bag.slots; i++) {
            inv.setInventorySlotContents(i, items[i]);
            addSlotToContainer(new Slot(inv, i, 89 - columns * 9 + i % columns * 18, 24 + i / columns * 18) {

                @Override
                public boolean isItemValid(ItemStack stack) {
                    return bag.accepts(stack);
                }
            });
        }
        addPlayerSlots(84, true);
    }

    public ItemStack stack() {
        ItemStack stack = player.inventory.mainInventory[held];
        return stack != null && stack.getItem() == bag ? stack : null;
    }

    @Override
    public void detectAndSendChanges() {
        if (stack() != null && !player.worldObj.isRemote) {
            ItemStack[] items = new ItemStack[bag.slots];
            for (int i = 0; i < items.length; i++) items[i] = inv.getStackInSlot(i);
            bag.setItems(stack(), items);
        }
        super.detectAndSendChanges();
    }

    @Override
    public void onContainerClosed(EntityPlayer user) {
        detectAndSendChanges();
        super.onContainerClosed(user);
    }

    @Override
    protected int lockedHotbar() {
        return held;
    }

    @Override
    public boolean canInteractWith(EntityPlayer user) {
        return stack() != null;
    }
}
