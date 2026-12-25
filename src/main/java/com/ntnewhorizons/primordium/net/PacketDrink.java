package com.ntnewhorizons.primordium.net;

import com.ntnewhorizons.primordium.player.PrimEvents;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The player right clicked water with an empty hand */
public class PacketDrink implements IMessage {

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<PacketDrink, IMessage> {

        @Override
        public IMessage onMessage(PacketDrink message, MessageContext context) {
            PrimEvents.drinkFromWorld(context.getServerHandler().playerEntity);
            return null;
        }
    }
}
