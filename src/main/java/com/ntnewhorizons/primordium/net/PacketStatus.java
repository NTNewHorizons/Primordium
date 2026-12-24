package com.ntnewhorizons.primordium.net;

import com.ntnewhorizons.primordium.player.Hud;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Water for the bar, and the soil under the crosshair while a hoe is held */
public class PacketStatus implements IMessage {

    public float water;
    public int drunk;
    public byte[] soil = { -1, -1, -1, -1 };

    @Override
    public void fromBytes(ByteBuf buf) {
        water = buf.readFloat();
        drunk = buf.readInt();
        buf.readBytes(soil);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(water);
        buf.writeInt(drunk);
        buf.writeBytes(soil);
    }

    public static class Handler implements IMessageHandler<PacketStatus, IMessage> {

        @Override
        public IMessage onMessage(PacketStatus message, MessageContext context) {
            Hud.water = message.water;
            Hud.drunk = message.drunk;
            Hud.soil = message.soil;
            return null;
        }
    }
}
