package com.ntnewhorizons.primordium.tile;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.recipe.Grinding;

/** Slot 0 goes in, 1 comes out, 2 is the handstone. Four turns by hand grind one thing. */
public class TileQuern extends TileMachine {

    private static final int TURNS = 4;
    private int turned;

    public TileQuern() {
        super(3, 1);
    }

    @Override
    public int[][] getLayout() {
        return new int[][] { { 66, 47 }, { 93, 47 }, { 93, 20 } };
    }

    private Grinding.Recipe getRecipe() {
        Grinding.Recipe recipe = slots[2] == null ? null : Grinding.find(slots[0]);
        return recipe != null && slots[0].stackSize >= recipe.count() && fits(1, recipe.output) ? recipe : null;
    }

    public boolean turn() {
        Grinding.Recipe recipe = getRecipe();
        if (recipe == null) return false;
        if (++turned >= TURNS) {
            turned = 0;
            use(0, recipe.count());
            addTo(1, recipe.output);
            if (slots[2].attemptDamageItem(1, worldObj.rand)) slots[2] = null;
        }
        markDirty();
        return true;
    }

    @Override
    public boolean click(EntityPlayer player, ItemStack held, int side, float hx, float hy, float hz) {
        if (side != 1 || player.isSneaking() || !turn()) return false;
        worldObj.playSoundEffect(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, "dig.gravel", 0.5F, 0.6F);
        return true;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot == 2 ? stack.getItem() == PItems.material.get("handstone")
            : slot == 0 && Grinding.find(stack) != null;
    }

    @Override
    public int getSlotLimit(int slot) {
        return slot == 2 ? 1 : 64;
    }

    @Override
    public boolean isOutput(int slot) {
        return slot == 1;
    }

    @Override
    protected void updateFields() {
        fields[0] = turned * 100 / TURNS;
    }

    @Override
    public void addLines(List<String> lines) {
        if (fields[0] > 0) lines.add(fields[0] + "%");
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        turned = nbt.getInteger("turned");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("turned", turned);
    }
}
