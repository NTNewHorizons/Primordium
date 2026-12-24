package com.ntnewhorizons.primordium;

import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.gui.GuiHandler;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.recipe.Recipes;
import com.ntnewhorizons.primordium.world.GroundStones;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.GameRegistry;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        Config.init(event.getSuggestedConfigurationFile());
        PItems.register();
        PBlocks.register();
        cpw.mods.fml.common.registry.EntityRegistry.registerModEntity(
            com.ntnewhorizons.primordium.entity.EntityThrownItem.class,
            "thrown_item",
            0,
            Primordium.instance,
            64,
            10,
            true);
        cpw.mods.fml.common.registry.EntityRegistry.registerModEntity(
            com.ntnewhorizons.primordium.entity.EntityCoracle.class,
            "coracle",
            1,
            Primordium.instance,
            80,
            3,
            true);
    }

    public void init(FMLInitializationEvent event) {
        PItems.registerOres();
        com.ntnewhorizons.primordium.recipe.Firing.register();
        Recipes.register();
        com.ntnewhorizons.primordium.net.Net.register();
        com.ntnewhorizons.primordium.player.PrimEvents events = new com.ntnewhorizons.primordium.player.PrimEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance()
            .bus()
            .register(events);
        MinecraftForge.EVENT_BUS.register(new com.ntnewhorizons.primordium.animal.Animals());
        com.ntnewhorizons.primordium.food.Fishing fishing = new com.ntnewhorizons.primordium.food.Fishing();
        MinecraftForge.EVENT_BUS.register(fishing);
        FMLCommonHandler.instance()
            .bus()
            .register(fishing);
        com.ntnewhorizons.primordium.player.Progress.register();
        cpw.mods.fml.common.event.FMLInterModComms
            .sendMessage("Waila", "register", "com.ntnewhorizons.primordium.compat.WailaPlugin.register");
        sendHandlerInfo();
        NetworkRegistry.INSTANCE.registerGuiHandler(Primordium.instance, new GuiHandler());
        // after every ore generator, so the veins are already there
        GameRegistry.registerWorldGenerator(new GroundStones(), 1000);
        EventHandler handler = new EventHandler();
        MinecraftForge.EVENT_BUS.register(handler);
        FMLCommonHandler.instance()
            .bus()
            .register(handler);
    }

    private static void sendHandlerInfo() {
        String[][] pages = { { "KnappingPage", "primordium:rock" }, { "KilnPage", "primordium:unfired" },
            { "AnvilPage", "primordium:anvil_bronze" }, { "AlloyPage", "primordium:crucible" },
            { "BarrelPage", "primordium:barrel" }, { "GrindingPage", "primordium:quern" },
            { "WeavingPage", "primordium:loom" }, { "CastingPage", "primordium:mold" } };
        for (String[] page : pages) {
            net.minecraft.nbt.NBTTagCompound nbt = new net.minecraft.nbt.NBTTagCompound();
            nbt.setString("handler", "com.ntnewhorizons.primordium.nei.PrimHandler$" + page[0]);
            nbt.setString("modName", "Primordium");
            nbt.setString("modId", Primordium.MODID);
            nbt.setBoolean("modRequired", true);
            nbt.setString("itemName", page[1]);
            nbt.setInteger("handlerHeight", 65);
            nbt.setInteger("handlerWidth", 166);
            nbt.setInteger("maxRecipesPerPage", 2);
            nbt.setInteger("yShift", 0);
            cpw.mods.fml.common.event.FMLInterModComms.sendMessage("NotEnoughItems", "registerHandlerInfo", nbt);
        }
    }

    public void postInit(FMLPostInitializationEvent event) {}

    public void loadComplete(FMLLoadCompleteEvent event) {
        Recipes.gateProgression();
    }

    /** Our own answer to a right click on a block */
    public void takeClick(PlayerInteractEvent event) {
        event.setCanceled(true);
    }

    public long getTime() {
        MinecraftServer server = MinecraftServer.getServer();
        return server == null || server.worldServers.length == 0 ? 0 : server.worldServers[0].getTotalWorldTime();
    }
}
