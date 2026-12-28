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
    }

    public void init(FMLInitializationEvent event) {
        Recipes.register();
        com.ntnewhorizons.primordium.player.PrimEvents events = new com.ntnewhorizons.primordium.player.PrimEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance()
            .bus()
            .register(events);
        MinecraftForge.EVENT_BUS.register(new com.ntnewhorizons.primordium.animal.Animals());
        com.ntnewhorizons.primordium.player.Progress.register();
        cpw.mods.fml.common.event.FMLInterModComms
            .sendMessage("Waila", "register", "com.ntnewhorizons.primordium.compat.WailaPlugin.register");
        if (cpw.mods.fml.common.Loader.isModLoaded("TConstruct"))
            MinecraftForge.EVENT_BUS.register(new com.ntnewhorizons.primordium.compat.Tinkers.Handler());
        sendHandlerInfo();
        NetworkRegistry.INSTANCE.registerGuiHandler(Primordium.instance, new GuiHandler());
        // after NTM, so the veins are already there
        GroundStones stones = new GroundStones();
        GameRegistry.registerWorldGenerator(stones, 1000);
        MinecraftForge.ORE_GEN_BUS.register(stones);
        EventHandler handler = new EventHandler();
        MinecraftForge.EVENT_BUS.register(handler);
        FMLCommonHandler.instance()
            .bus()
            .register(handler);
    }

    private static void sendHandlerInfo() {
        String[][] pages = { { "InWorldPage", "primordium:straw", "65" }, { "KnappingPage", "primordium:rock", "86" },
            { "CampfirePage", "primordium:campfire", "65" }, { "PotPage", "primordium:pot", "65" },
            { "KilnPage", "primordium:unfired", "65" }, { "MeltingPage", "primordium:vessel", "65" },
            { "AlloyPage", "primordium:crucible", "65" }, { "CastingPage", "primordium:mold", "65" },
            { "AnvilPage", "primordium:anvil_bronze", "65" }, { "WeldingPage", "primordium:anvil_bronze", "65" },
            { "BloomeryPage", "primordium:bloomery", "65" }, { "BlastFurnacePage", "primordium:blast_furnace", "65" },
            { "BarrelPage", "primordium:barrel", "65" }, { "GrindingPage", "primordium:quern", "65" },
            { "WashingPage", "primordium:pan", "65" } };
        for (String[] page : pages) {
            net.minecraft.nbt.NBTTagCompound nbt = new net.minecraft.nbt.NBTTagCompound();
            nbt.setString("handler", "com.ntnewhorizons.primordium.nei.Pages$" + page[0]);
            nbt.setString("modName", "Primordium");
            nbt.setString("modId", Primordium.MODID);
            nbt.setBoolean("modRequired", true);
            nbt.setString("itemName", page[1]);
            nbt.setInteger("handlerHeight", Integer.parseInt(page[2]));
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
