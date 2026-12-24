package com.ntnewhorizons.primordium.net;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.player.PrimEvents;
import com.ntnewhorizons.primordium.tile.TilePlaced;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The player wants the held item to lie on the ground */
public class PacketPlace implements IMessage {

    private int x;
    private int y;
    private int z;

    public PacketPlace() {}

    public PacketPlace(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
    }

    public static boolean place(EntityPlayerMP player, int x, int y, int z) {
        World world = player.worldObj;
        ItemStack held = player.getHeldItem();
        if (held == null || player.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) > 36
            || !world.blockExists(x, y, z)
            || !player.canPlayerEdit(x, y, z, 1, held)) return false;
        if (world.getBlock(x, y, z) != PBlocks.placed) {
            if (!world.isAirBlock(x, y + 1, z) || !World.doesBlockHaveSolidTopSurface(world, x, y, z)) return false;
            world.setBlock(x, y + 1, z, PBlocks.placed);
            y++;
        }
        boolean put = ((TilePlaced) world.getTileEntity(x, y, z)).put(held);
        if (held.stackSize <= 0) player.inventory.mainInventory[player.inventory.currentItem] = null;
        player.inventoryContainer.detectAndSendChanges();
        return put;
    }

    public static class Handler implements IMessageHandler<PacketPlace, IMessage> {

        @Override
        public IMessage onMessage(PacketPlace message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (message.y < 0) PrimEvents.drinkFromWorld(player);
            else place(player, message.x, message.y, message.z);
            return null;
        }
    }
}
