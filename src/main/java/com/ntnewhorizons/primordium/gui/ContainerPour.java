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
    private final InventoryBasic inv = new InventoryBasic("pour", false, 1);

    public ContainerPour(EntityPlayer player) {
        super(player);
        held = player.inventory.currentItem;
        addSlotToContainer(new Slot(inv, 0, 80, 34) {

            @Override
            public boolean isItemValid(ItemStack stack) {
                Metal metal = vessel() == null ? null : ItemVessel.getMetal(vessel());
                return metal != null && stack.getItem() instanceof ItemMold && ItemMold.accepts(stack, metal);
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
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
        if (vessel == null || mold == null || !ItemVessel.isLiquid(vessel)) return;
        Metal metal = ItemVessel.getMetal(vessel);
        int units = ItemMold.units(mold);
        if (!ItemMold.accepts(mold, metal) || ItemVessel.getUnits(vessel) < units) return;
        ItemStack rest = mold.splitStack(mold.stackSize - 1);
        if (rest.stackSize > 0 && !player.inventory.addItemStackToInventory(rest))
            player.dropPlayerItemWithRandomChoice(rest, false);
        inv.setInventorySlotContents(0, ItemMold.fill(mold, metal, ItemHeat.get(vessel)));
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
        ItemStack left = inv.getStackInSlotOnClosing(0);
        if (left != null && !user.inventory.addItemStackToInventory(left))
            user.dropPlayerItemWithRandomChoice(left, false);
    }

    @Override
    public boolean canInteractWith(EntityPlayer user) {
        return vessel() != null;
    }
}
