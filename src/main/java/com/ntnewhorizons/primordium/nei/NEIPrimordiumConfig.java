package com.ntnewhorizons.primordium.nei;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.Tags;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;

public class NEIPrimordiumConfig implements IConfigureNEI {

    @Override
    public void loadConfig() {
        for (PrimHandler handler : PrimHandler.all()) {
            API.registerRecipeHandler(handler);
            API.registerUsageHandler(handler);
        }
    }

    @Override
    public String getName() {
        return Primordium.MODID;
    }

    @Override
    public String getVersion() {
        return Tags.VERSION;
    }
}
