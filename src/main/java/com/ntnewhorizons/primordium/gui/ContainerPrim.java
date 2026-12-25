package com.ntnewhorizons.primordium.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.tile.TileInv;

public abstract class ContainerPrim extends Container {

    protected final EntityPlayer player;
    /** Number of slots before the player's inventory */
    protected int own;

    public ContainerPrim(EntityPlayer player) {
        this.player = player;
    }

    protected void addPlayerSlots(int y, boolean lockHeld) {
        own = inventorySlots.size();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++)
                addSlotToContainer(new Slot(player.inventory, col + row * 9 + 9, 8 + col * 18, y + row * 18));
        }
        for (int col = 0; col < 9; col++) {
            final boolean locked = lockHeld && col == player.inventory.currentItem;
            addSlotToContainer(new Slot(player.inventory, col, 8 + col * 18, y + 58) {

                @Override
                public boolean canTakeStack(EntityPlayer user) {
                    return !locked;
                }

                @Override
                public boolean isItemValid(ItemStack stack) {
                    return !locked;
                }
            });
        }
    }

    @Override
    public ItemStack slotClick(int slot, int button, int mode, EntityPlayer user) {
        // number keys would swap a held vessel out of its locked slot
        if (mode == 2 && lockedHotbar() == button) return null;
        if (mode == 2 && slot >= 0 && slot < own && button >= 0 && button < 9) {
            // vanilla ignores the slot's limit here and puts the whole stack in
            Slot target = (Slot) inventorySlots.get(slot);
            ItemStack stack = user.inventory.getStackInSlot(button);
            int limit = target.getSlotStackLimit();
            if (stack != null && stack.stackSize > limit && !target.getHasStack() && target.isItemValid(stack)) {
                target.putStack(stack.splitStack(limit));
                user.inventory.markDirty();
                return null;
            }
        }
        return super.slotClick(slot, button, mode, user);
    }

    protected int lockedHotbar() {
        return -1;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer user, int index) {
        Slot slot = (Slot) inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        ItemStack before = stack.copy();
        if (index < own) {
            if (!mergeItemStack(stack, own, inventorySlots.size(), true)) return null;
        } else if (!mergeOwn(stack)) {
            return null;
        }
        if (stack.stackSize == before.stackSize) return null;
        slot.onSlotChange(stack, before);
        if (stack.stackSize <= 0) slot.putStack(null);
        else slot.onSlotChanged();
        slot.onPickupFromSlot(user, stack);
        return before;
    }

    /** Like mergeItemStack, but asks the slots what they take and how much of it */
    private boolean mergeOwn(ItemStack stack) {
        boolean moved = false;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < own && stack.stackSize > 0; i++) {
                Slot slot = (Slot) inventorySlots.get(i);
                if (!slot.isItemValid(stack)) continue;
                ItemStack there = slot.getStack();
                int max = Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize());
                if (pass == 0) {
                    if (there == null || !there.isItemEqual(stack) || !ItemStack.areItemStackTagsEqual(there, stack))
                        continue;
                    int amount = Math.min(max - there.stackSize, stack.stackSize);
                    if (amount <= 0) continue;
                    there.stackSize += amount;
                    stack.stackSize -= amount;
                    slot.onSlotChanged();
                    moved = true;
                } else if (there == null) {
                    slot.putStack(stack.splitStack(Math.min(max, stack.stackSize)));
                    moved = true;
                }
            }
        }
        return moved;
    }

    /** A slot that asks the inventory what fits */
    protected static class SlotValid extends Slot {

        public SlotValid(IInventory inv, int index, int x, int y) {
            super(inv, index, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return inventory.isItemValidForSlot(getSlotIndex(), stack);
        }

        @Override
        public int getSlotStackLimit() {
            return inventory instanceof TileInv ? ((TileInv) inventory).getSlotLimit(getSlotIndex())
                : super.getSlotStackLimit();
        }
    }
}
