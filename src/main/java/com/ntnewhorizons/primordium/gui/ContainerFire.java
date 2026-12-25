package com.ntnewhorizons.primordium.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ICrafting;

import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.tile.TileCampfire;
import com.ntnewhorizons.primordium.tile.TileFire;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Forge and campfire, the slots stand where TFC Modern's windows have them */
public class ContainerFire extends ContainerPrim {

    private static final int[][] FORGE = { { 80, 70 }, { 98, 52 }, { 62, 52 }, { 116, 34 }, { 44, 34 }, { 80, 52 },
        { 98, 34 }, { 62, 34 }, { 116, 16 }, { 44, 16 }, { 152, 16 }, { 152, 34 }, { 152, 52 }, { 152, 70 } };
    private static final int[][] LOGS = { { 8, 70 }, { 8, 52 }, { 8, 34 }, { 8, 16 } };
    private static final int[][] OPEN = { { 80, 29 }, { 71, 57 }, { 89, 57 } };
    private static final int[][] GRILL = { { 62, 20 }, { 80, 20 }, { 98, 20 }, { 116, 20 }, { 134, 20 } };
    private static final int[][] POT = { { 65, 23 }, { 83, 23 }, { 56, 41 }, { 74, 41 }, { 92, 41 } };

    public final TileFire tile;
    /** What stands over the campfire */
    public final int top;
    private final int[] sent = { -1, -1, -1, -1 };

    public ContainerFire(EntityPlayer player, TileFire tile) {
        super(player);
        this.tile = tile;
        top = tile instanceof TileCampfire ? ((TileCampfire) tile).getTop() : 0;
        if (tile instanceof TileCampfire) {
            place(LOGS);
            place(top == TileCampfire.POT ? POT : top == TileCampfire.GRILL ? GRILL : OPEN);
        } else {
            place(FORGE);
        }
        addPlayerSlots(104, false);
    }

    private void place(int[][] places) {
        for (int[] at : places) addSlotToContainer(new SlotValid(tile, inventorySlots.size(), at[0], at[1]));
    }

    private int[] state() {
        if (!(tile instanceof TileCampfire)) return new int[] { (int) tile.temp };
        TileCampfire fire = (TileCampfire) tile;
        return new int[] { (int) tile.temp, fire.liquid == null ? -1 : fire.liquid.ordinal(), fire.amount,
            fire.boiled };
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        int[] now = state();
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
        if (!(tile instanceof TileCampfire)) return;
        TileCampfire fire = (TileCampfire) tile;
        if (id == 1) fire.liquid = Liquid.of((short) value);
        if (id == 2) fire.amount = value;
        if (id == 3) fire.boiled = value;
    }

    @Override
    public boolean canInteractWith(EntityPlayer user) {
        return tile.isUseableByPlayer(user)
            && (!(tile instanceof TileCampfire) || ((TileCampfire) tile).getTop() == top);
    }
}
