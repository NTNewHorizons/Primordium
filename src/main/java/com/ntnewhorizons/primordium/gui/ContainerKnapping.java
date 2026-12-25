package com.ntnewhorizons.primordium.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.recipe.Knapping;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ContainerKnapping extends ContainerPrim {

    public final Knapping.Material material;
    /** One bit per piece that is still there */
    public int pieces = (1 << 25) - 1;
    private int sent = -1;
    private boolean paid;
    private final InventoryBasic result = new InventoryBasic("result", false, 1);

    public ContainerKnapping(EntityPlayer player, Knapping.Material material) {
        super(player);
        this.material = material;
        addSlotToContainer(new Slot(result, 0, 128, 46) {

            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public void onPickupFromSlot(EntityPlayer user, ItemStack stack) {
                pieces = 0;
                super.onPickupFromSlot(user, stack);
            }
        });
        addPlayerSlots(104, true);
    }

    @Override
    protected int lockedHotbar() {
        return player.inventory.currentItem;
    }

    @Override
    public boolean enchantItem(EntityPlayer user, int button) {
        if (button < 0 || button >= 25 || (pieces & 1 << button) == 0) return false;
        if (!paid) {
            ItemStack held = user.getHeldItem();
            if (Knapping.materialOf(held) != material || held.stackSize < material.needed) return false;
            if (!user.capabilities.isCreativeMode) held.stackSize -= material.used;
            if (held.stackSize <= 0) user.inventory.mainInventory[user.inventory.currentItem] = null;
            paid = true;
        }
        pieces &= ~(1 << button);
        result.setInventorySlotContents(0, Knapping.find(material, pieces));
        user.worldObj.playSoundAtEntity(
            user,
            material == Knapping.Material.ROCK ? "dig.stone" : "dig.gravel",
            0.5F,
            1.2F + user.worldObj.rand.nextFloat() * 0.3F);
        detectAndSendChanges();
        return true;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (sent == pieces) return;
        for (Object crafter : crafters) {
            ((ICrafting) crafter).sendProgressBarUpdate(this, 0, pieces & 0x1FFF);
            ((ICrafting) crafter).sendProgressBarUpdate(this, 1, pieces >> 13);
        }
        sent = pieces;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int value) {
        if (id == 0) pieces = pieces & ~0x1FFF | value;
        else pieces = pieces & 0x1FFF | value << 13;
    }

    @Override
    public void onContainerClosed(EntityPlayer user) {
        super.onContainerClosed(user);
        ItemStack left = result.getStackInSlotOnClosing(0);
        if (left != null && !user.worldObj.isRemote && !user.inventory.addItemStackToInventory(left))
            user.dropPlayerItemWithRandomChoice(left, false);
    }

    @Override
    public boolean canInteractWith(EntityPlayer user) {
        return true;
    }
}
