package com.ntnewhorizons.primordium.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;

import com.ntnewhorizons.primordium.block.BlockMachine;
import com.ntnewhorizons.primordium.recipe.Recipes;

/** Burns oil or tallow, one item lasts a day */
public class TileLamp extends TileMachine implements BlockMachine.ILit {

    private static final int PER_ITEM = 24000;
    private int fuel;
    private boolean lit;

    public TileLamp() {
        super(0, 0);
    }

    @Override
    public int[][] getLayout() {
        return new int[0][];
    }

    @Override
    public boolean hasGui() {
        return false;
    }

    @Override
    public boolean click(EntityPlayer player, ItemStack held, int side, float hx, float hy, float hz) {
        if (Recipes.isLampFuel(held) && fuel <= PER_ITEM * 7) {
            fuel += PER_ITEM;
            ItemStack left = held.getItem()
                .hasContainerItem(held)
                    ? held.getItem()
                        .getContainerItem(held)
                    : null;
            held.stackSize--;
            if (left != null) give(player, left);
            markDirty();
        } else if (held == null && lit) {
            lit = false;
            change();
        }
        player.addChatMessage(new ChatComponentTranslation("chat.primordium.lamp", fuel * 100 / (PER_ITEM * 8)));
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || !lit || --fuel > 0) return;
        lit = false;
        change();
    }

    private void change() {
        worldObj.func_147451_t(xCoord, yCoord, zCoord);
        sync();
    }

    @Override
    public boolean isBurning() {
        return lit;
    }

    @Override
    public boolean ignite() {
        if (lit || fuel <= 0) return lit;
        lit = true;
        change();
        return true;
    }

    @Override
    public void onDataPacket(net.minecraft.network.NetworkManager net,
        net.minecraft.network.play.server.S35PacketUpdateTileEntity packet) {
        super.onDataPacket(net, packet);
        worldObj.func_147451_t(xCoord, yCoord, zCoord);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        fuel = nbt.getInteger("fuel");
        lit = nbt.getBoolean("lit");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("fuel", fuel);
        nbt.setBoolean("lit", lit);
    }
}
