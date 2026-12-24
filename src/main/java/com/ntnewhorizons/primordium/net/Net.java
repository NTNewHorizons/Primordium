package com.ntnewhorizons.primordium.net;

import com.ntnewhorizons.primordium.Primordium;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public class Net {

    public static final SimpleNetworkWrapper WRAPPER = NetworkRegistry.INSTANCE.newSimpleChannel(Primordium.MODID);

    public static void register() {
        WRAPPER.registerMessage(PacketStatus.Handler.class, PacketStatus.class, 0, Side.CLIENT);
        WRAPPER.registerMessage(PacketPlace.Handler.class, PacketPlace.class, 1, Side.SERVER);
    }
}
