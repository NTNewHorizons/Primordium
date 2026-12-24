package com.ntnewhorizons.primordium;

import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.ntnewhorizons.primordium.tile.TilePitKiln;
import com.ntnewhorizons.primordium.tile.render.RenderPitKiln;

import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        FMLCommonHandler.instance()
            .bus()
            .register(this);
        ClientRegistry.bindTileEntitySpecialRenderer(TilePitKiln.class, new RenderPitKiln());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.ntnewhorizons.primordium.tile.TileMoldTable.class,
            new com.ntnewhorizons.primordium.tile.render.RenderItems());
        com.ntnewhorizons.primordium.tile.render.RenderItems items = new com.ntnewhorizons.primordium.tile.render.RenderItems();
        ClientRegistry.bindTileEntitySpecialRenderer(com.ntnewhorizons.primordium.tile.TileRack.class, items);
        ClientRegistry.bindTileEntitySpecialRenderer(com.ntnewhorizons.primordium.tile.TilePlaced.class, items);
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.ntnewhorizons.primordium.mech.TileWheel.class,
            new com.ntnewhorizons.primordium.mech.RenderWheel());
        com.ntnewhorizons.primordium.block.Shapes.renderId = cpw.mods.fml.client.registry.RenderingRegistry
            .getNextAvailableRenderId();
        com.ntnewhorizons.primordium.block.Shapes.flatId = cpw.mods.fml.client.registry.RenderingRegistry
            .getNextAvailableRenderId();
        cpw.mods.fml.client.registry.RenderingRegistry
            .registerBlockHandler(new com.ntnewhorizons.primordium.block.Shapes.Renderer());
        cpw.mods.fml.client.registry.RenderingRegistry
            .registerBlockHandler(new com.ntnewhorizons.primordium.block.GroundModel.Renderer());
        com.ntnewhorizons.primordium.building.BlockCarved.renderId = cpw.mods.fml.client.registry.RenderingRegistry
            .getNextAvailableRenderId();
        cpw.mods.fml.client.registry.RenderingRegistry
            .registerBlockHandler(new com.ntnewhorizons.primordium.building.RenderCarved());
        com.ntnewhorizons.primordium.player.Hud hud = new com.ntnewhorizons.primordium.player.Hud();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(hud);
        FMLCommonHandler.instance()
            .bus()
            .register(hud);
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(
            com.ntnewhorizons.primordium.entity.EntityThrownItem.class,
            new com.ntnewhorizons.primordium.entity.RenderThrownItem());
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(
            com.ntnewhorizons.primordium.entity.EntityCoracle.class,
            new com.ntnewhorizons.primordium.entity.RenderCoracle());
    }

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (Primordium.MODID.equals(event.modID)) {
            Config.synchronizeConfiguration();
        }
    }

    /** A click canceled on the client is never sent, so send it here */
    @Override
    public void takeClick(PlayerInteractEvent event) {
        super.takeClick(event);
        if (!event.world.isRemote) return;
        Minecraft mc = Minecraft.getMinecraft();
        mc.thePlayer.swingItem();
        mc.getNetHandler()
            .addToSendQueue(
                new C08PacketPlayerBlockPlacement(
                    event.x,
                    event.y,
                    event.z,
                    event.face,
                    event.entityPlayer.getHeldItem(),
                    0.5F,
                    1,
                    0.5F));
    }

    @Override
    public long getTime() {
        if (FMLCommonHandler.instance()
            .getEffectiveSide()
            .isServer()) return super.getTime();
        Minecraft mc = Minecraft.getMinecraft();
        return mc.theWorld == null ? 0 : mc.theWorld.getTotalWorldTime();
    }
}
