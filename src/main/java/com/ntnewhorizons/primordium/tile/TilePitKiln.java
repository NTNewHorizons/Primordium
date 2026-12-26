package com.ntnewhorizons.primordium.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.block.BlockPitKiln;
import com.ntnewhorizons.primordium.block.BlockTile;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.recipe.Firing;
import com.ntnewhorizons.primordium.recipe.Recipes;

/** Slots 0-3 pottery, 4 straw, 5-12 logs of any wood */
public class TilePitKiln extends TileInv implements IStatus {

    private static final int NEEDED = 8;

    private long done = -1;

    public TilePitKiln() {
        super(5 + NEEDED);
    }

    private int count(int slot) {
        return slots[slot] == null ? 0 : slots[slot].stackSize;
    }

    private int logs() {
        int logs = 0;
        for (int i = 5; i < slots.length; i++) logs += count(i);
        return logs;
    }

    public void click(EntityPlayer player, ItemStack held, float hx, float hz) {
        if (done >= 0) return;
        if (count(4) == 0) {
            int slot = (hx > 0.5F ? 1 : 0) + (hz > 0.5F ? 2 : 0);
            if (Firing.accepts(held)) {
                if (slots[slot] != null) for (slot = 0; slot < 4 && slots[slot] != null; slot++);
                if (slot < 4) slots[slot] = held.splitStack(1);
            } else if (held == null || held.getItem() != PItems.straw) {
                if (slots[slot] == null) for (slot = 0; slot < 3 && slots[slot] == null; slot++);
                if (slots[slot] == null) return;
                give(player, slots[slot]);
                slots[slot] = null;
                if (isEmpty()) {
                    worldObj.setBlockToAir(xCoord, yCoord, zCoord);
                    return;
                }
            }
        }
        if (held != null && held.stackSize > 0) {
            if (held.getItem() == PItems.straw && count(4) < NEEDED) fill(4, held, NEEDED - count(4));
            else if (count(4) == NEEDED && logs() < NEEDED && Recipes.isLog(held)) {
                int slot = 5;
                while (slots[slot] != null && !slots[slot].isItemEqual(held)) slot++;
                fill(slot, held, NEEDED - logs());
            }
        }
        player.inventoryContainer.detectAndSendChanges();
        updateStage();
    }

    @Override
    public void addStatus(java.util.List<net.minecraft.util.IChatComponent> lines) {
        if (done >= 0) lines.add(
            new net.minecraft.util.ChatComponentTranslation(
                "status.primordium.burning",
                Math.max(0, done - worldObj.getTotalWorldTime()) / 20));
        else if (logs() < NEEDED)
            lines.add(new net.minecraft.util.ChatComponentTranslation("status.primordium.kiln", count(4), logs()));
        else lines.add(new net.minecraft.util.ChatComponentTranslation("status.primordium.light"));
    }

    private void fill(int slot, ItemStack held, int room) {
        int amount = Math.min(room, held.stackSize);
        if (slots[slot] == null) slots[slot] = held.splitStack(amount);
        else {
            slots[slot].stackSize += amount;
            held.stackSize -= amount;
        }
        worldObj
            .playSoundEffect(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, slot == 4 ? "dig.grass" : "dig.wood", 1F, 0.8F);
    }

    private void give(EntityPlayer player, ItemStack stack) {
        if (!player.inventory.addItemStackToInventory(stack)) BlockTile.drop(worldObj, xCoord, yCoord, zCoord, stack);
    }

    private boolean isEmpty() {
        for (ItemStack stack : slots) if (stack != null) return false;
        return true;
    }

    private void updateStage() {
        int stage = (count(4) + 1) / 2 + (logs() + 1) / 2;
        worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, done >= 0 ? BlockPitKiln.BURNING : stage, 3);
        sync();
    }

    public boolean light() {
        if (done >= 0 || logs() < NEEDED || !BlockTile.walled(worldObj, xCoord, yCoord, zCoord)) return false;
        if (!worldObj.isAirBlock(xCoord, yCoord + 1, zCoord)
            && worldObj.getBlock(xCoord, yCoord + 1, zCoord) != Blocks.fire) return false;
        done = worldObj.getTotalWorldTime() + Config.pitKilnTicks;
        worldObj.setBlock(xCoord, yCoord + 1, zCoord, Blocks.fire);
        updateStage();
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || done < 0) return;
        if (worldObj.getTotalWorldTime() < done) {
            if (worldObj.getTotalWorldTime() % 40 == 0 && worldObj.isAirBlock(xCoord, yCoord + 1, zCoord))
                worldObj.setBlock(xCoord, yCoord + 1, zCoord, Blocks.fire);
            return;
        }
        for (int i = 0; i < 4; i++) if (slots[i] != null) slots[i] = Firing.fire(slots[i]);
        slots[4] = null;
        for (int i = 5; i < slots.length; i++) slots[i] = null;
        done = -1;
        if (worldObj.getBlock(xCoord, yCoord + 1, zCoord) == Blocks.fire)
            worldObj.setBlockToAir(xCoord, yCoord + 1, zCoord);
        updateStage();
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        done = nbt.getLong("done");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setLong("done", done);
    }
}
