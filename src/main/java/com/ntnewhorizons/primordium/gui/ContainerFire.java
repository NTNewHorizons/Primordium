package com.ntnewhorizons.primordium.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.tile.TileFire;
import com.ntnewhorizons.primordium.tile.TileFirepit;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Firepit and forge */
public class ContainerFire extends ContainerPrim {

    public final TileFire tile;
    private final int[] sent = { -1, -1, -1 };

    public ContainerFire(EntityPlayer player, TileFire tile) {
        super(player);
        this.tile = tile;
        if (tile instanceof TileFirepit) {
            for (int i = 0; i < 4; i++)
                addSlotToContainer(new SlotValid(tile, i, 26 + (i & 1) * 18, 26 + (i >> 1) * 18));
            addSlotToContainer(new SlotValid(tile, TileFirepit.INPUT, 89, 35));
            addSlotToContainer(new Slot(tile, TileFirepit.OUTPUT, 143, 35) {

                @Override
                public boolean isItemValid(ItemStack stack) {
                    return false;
                }
            });
        } else {
            for (int i = 0; i < 5; i++) addSlotToContainer(new SlotValid(tile, i, 44 + i * 18, 53));
            for (int i = 0; i < 5; i++) addSlotToContainer(new SlotValid(tile, 5 + i, 44 + i * 18, 22));
        }
        addPlayerSlots(84, false);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        int[] now = { (int) tile.temp, tile.burnLeft, tile.burnTotal };
        for (int i = 0; i < now.length; i++) {
            if (now[i] == sent[i]) continue;
            for (Object crafter : crafters) ((ICrafting) crafter).sendProgressBarUpdate(this, i, now[i]);
            sent[i] = now[i];
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int value) {
        if (id == 0) tile.temp = value;
        if (id == 1) tile.burnLeft = value;
        if (id == 2) tile.burnTotal = value;
    }

    @Override
    public boolean canInteractWith(EntityPlayer user) {
        return tile.isUseableByPlayer(user);
    }
}
