package com.ntnewhorizons.primordium.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.ItemMold;
import com.ntnewhorizons.primordium.item.ItemVessel;

public class ContainerPour extends ContainerPrim {

    private final int held;
    private final InventoryBasic inv = new InventoryBasic("pour", false, 2);

    public ContainerPour(EntityPlayer player) {
        super(player);
        held = player.inventory.currentItem;
        addSlotToContainer(new Slot(inv, 0, 44, 34) {

            @Override
            public boolean isItemValid(ItemStack stack) {
                Metal metal = vessel() == null ? null : ItemVessel.getMetal(vessel());
                return metal != null && stack.getItem() instanceof ItemMold && ItemMold.accepts(stack, metal);
            }
        });
        addSlotToContainer(new Slot(inv, 1, 116, 34) {

            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }
        });
        addPlayerSlots(84, true);
    }

    public ItemStack vessel() {
        ItemStack stack = player.inventory.mainInventory[held];
        return stack != null && stack.getItem() instanceof ItemVessel ? stack : null;
    }

    @Override
    public void detectAndSendChanges() {
        pour();
        super.detectAndSendChanges();
    }

    private void pour() {
        ItemStack vessel = vessel();
        ItemStack mold = inv.getStackInSlot(0);
        if (vessel == null || mold == null || inv.getStackInSlot(1) != null || !ItemVessel.isLiquid(vessel)) return;
        Metal metal = ItemVessel.getMetal(vessel);
        int units = ItemMold.units(mold);
        if (ItemVessel.getUnits(vessel) < units) return;
        float temp = ItemHeat.get(vessel);
        inv.setInventorySlotContents(1, ItemMold.fill(mold, metal, temp));
        inv.decrStackSize(0, 1);
        ItemVessel.setMetal(vessel, metal, ItemVessel.getUnits(vessel) - units);
        player.worldObj.playSoundAtEntity(player, "random.fizz", 0.2F, 0.8F);
    }

    @Override
    protected int lockedHotbar() {
        return held;
    }

    @Override
    public void onContainerClosed(EntityPlayer user) {
        super.onContainerClosed(user);
        if (user.worldObj.isRemote) return;
        for (int i = 0; i < 2; i++) {
            ItemStack left = inv.getStackInSlotOnClosing(i);
            if (left != null && !user.inventory.addItemStackToInventory(left))
                user.dropPlayerItemWithRandomChoice(left, false);
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer user) {
        return vessel() != null;
    }
}
