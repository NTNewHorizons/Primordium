package com.ntnewhorizons.primordium;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.ntnewhorizons.primordium.item.PItems;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = Primordium.MODID,
    version = Tags.VERSION,
    name = "Primordium",
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "after:hbm;after:TConstruct;after:Mantle;after:ProjRed|Core;after:ProjRed|Exploration;after:harvestcraft",
    guiFactory = "com.ntnewhorizons.primordium.PrimordiumGuiFactory")
public class Primordium {

    public static final String MODID = "primordium";
    public static final Logger LOG = LogManager.getLogger(MODID);

    public static final CreativeTabs TAB = new CreativeTabs(MODID) {

        @Override
        public Item getTabIconItem() {
            return PItems.vessel;
        }
    };

    @Mod.Instance(MODID)
    public static Primordium instance;

    @SidedProxy(
        clientSide = "com.ntnewhorizons.primordium.ClientProxy",
        serverSide = "com.ntnewhorizons.primordium.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void serverStarting(cpw.mods.fml.common.event.FMLServerStartingEvent event) {
        event.registerServerCommand(new PrimCommand());
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        proxy.loadComplete(event);
    }
}
