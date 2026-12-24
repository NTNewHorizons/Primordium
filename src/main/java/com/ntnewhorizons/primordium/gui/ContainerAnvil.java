package com.ntnewhorizons.primordium.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.recipe.AnvilRecipe;
import com.ntnewhorizons.primordium.tile.TileAnvil;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ContainerAnvil extends ContainerPrim {

    public static final int PREVIOUS = 8;
    public static final int NEXT = 9;
    public static final int WELD = 10;

    public final TileAnvil tile;
    public int target;
    private int[] sent = { -99, -99, -99, -99, -99 };

    public ContainerAnvil(EntityPlayer player, TileAnvil tile) {
        super(player);
        this.tile = tile;
        addSlotToContainer(new SlotValid(tile, TileAnvil.INPUT, 12, 22));
        addSlotToContainer(new SlotValid(tile, TileAnvil.HAMMER, 12, 44));
        addSlotToContainer(new Slot(tile, TileAnvil.OUTPUT, 148, 33) {

            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }
        });
        addSlotToContainer(new SlotValid(tile, TileAnvil.WELD, 12, 66));
        addSlotToContainer(new SlotValid(tile, TileAnvil.FLUX, 148, 59));
        addPlayerSlots(122, false);
    }

    @Override
    public boolean enchantItem(EntityPlayer user, int button) {
        if (button >= 0 && button < AnvilRecipe.MOVES.length) tile.hit(button, user);
        else if (button == PREVIOUS) tile.changePlan(-1);
        else if (button == NEXT) tile.changePlan(1);
        else if (button == WELD) tile.weld(user);
        else return false;
        detectAndSendChanges();
        return true;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        AnvilRecipe recipe = tile.getRecipe();
        int[] now = { tile.work, recipe == null ? 0 : recipe.target(tile.getWorldObj()), tile.plan, tile.last,
            tile.second };
        for (int i = 0; i < now.length; i++) {
            if (now[i] == sent[i]) continue;
            for (Object crafter : crafters) ((ICrafting) crafter).sendProgressBarUpdate(this, i, now[i]);
            sent[i] = now[i];
        }
    }

    @Override
    public void addCraftingToCrafters(ICrafting crafter) {
        super.addCraftingToCrafters(crafter);
        java.util.Arrays.fill(sent, -99);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int value) {
        value = (short) value;
        if (id == 0) tile.work = value;
        if (id == 1) target = value;
        if (id == 2) tile.plan = value;
        if (id == 3) tile.last = value;
        if (id == 4) tile.second = value;
    }

    @Override
    public boolean canInteractWith(EntityPlayer user) {
        return tile.isUseableByPlayer(user);
    }
}
