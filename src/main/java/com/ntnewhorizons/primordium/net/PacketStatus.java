package com.ntnewhorizons.primordium.net;

import com.ntnewhorizons.primordium.player.Hud;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Water for the bar */
public class PacketStatus implements IMessage {

    public float water;

    @Override
    public void fromBytes(ByteBuf buf) {
        water = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(water);
    }

    public static class Handler implements IMessageHandler<PacketStatus, IMessage> {

        @Override
        public IMessage onMessage(PacketStatus message, MessageContext context) {
            Hud.water = message.water;
            return null;
        }
    }
}
