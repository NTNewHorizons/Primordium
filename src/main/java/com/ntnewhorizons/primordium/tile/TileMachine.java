package com.ntnewhorizons.primordium.tile;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** A machine whose window is built from these answers, so it needs no container or gui of its own */
public abstract class TileMachine extends TileInv {

    /** Numbers the open window gets from the server. Each has to fit in a short. */
    public final int[] fields;

    public TileMachine(int size, int fields) {
        super(size);
        this.fields = new int[fields];
    }

    /** Position of every slot, in slot order */
    public abstract int[][] getLayout();

    /** Height of the window above the player's inventory */
    public int getGuiHeight() {
        return 84;
    }

    protected void updateFields() {}

    public final void refreshFields() {
        updateFields();
    }

    public void addLines(List<String> lines) {}

    public String[] getButtons() {
        return new String[0];
    }

    public void press(int button, EntityPlayer player) {}

    /** Nothing can be put in these by hand */
    public boolean isOutput(int slot) {
        return false;
    }

    public int getSlotLimit(int slot) {
        return 64;
    }

    /** Right click with something in hand, before the window opens. True when that was all. */
    public boolean click(EntityPlayer player, ItemStack held, int side, float hx, float hy, float hz) {
        return false;
    }

    public boolean hasGui() {
        return true;
    }

    protected boolean addTo(int slot, ItemStack stack) {
        if (stack == null) return true;
        if (slots[slot] == null) {
            slots[slot] = stack.copy();
            return true;
        }
        if (!slots[slot].isItemEqual(stack) || !ItemStack.areItemStackTagsEqual(slots[slot], stack)
            || slots[slot].stackSize + stack.stackSize > stack.getMaxStackSize()) return false;
        slots[slot].stackSize += stack.stackSize;
        return true;
    }

    protected boolean fits(int slot, ItemStack stack) {
        return stack == null || slots[slot] == null
            || slots[slot].isItemEqual(stack) && ItemStack.areItemStackTagsEqual(slots[slot], stack)
                && slots[slot].stackSize + stack.stackSize <= stack.getMaxStackSize();
    }

    protected void use(int slot, int amount) {
        slots[slot].stackSize -= amount;
        if (slots[slot].stackSize <= 0) slots[slot] = null;
    }

    public static void give(EntityPlayer player, ItemStack stack) {
        if (stack != null && !player.inventory.addItemStackToInventory(stack))
            player.dropPlayerItemWithRandomChoice(stack, false);
        player.inventoryContainer.detectAndSendChanges();
    }
}
