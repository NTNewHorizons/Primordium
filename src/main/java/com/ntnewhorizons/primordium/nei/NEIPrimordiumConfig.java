package com.ntnewhorizons.primordium.nei;

import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.Tags;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.recipe.Recipes;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;

public class NEIPrimordiumConfig implements IConfigureNEI {

    @Override
    public void loadConfig() {
        for (PrimHandler handler : Pages.all()) {
            API.registerRecipeHandler(handler);
            API.registerUsageHandler(handler);
            for (ItemStack station : handler.stations()) API.addRecipeCatalyst(station, handler.getOverlayIdentifier());
        }
        for (int i = 0; i < PItems.INGOTS.length; i++) hide(new ItemStack(PItems.ingot, 1, i));
        API.hideItem(new ItemStack(PBlocks.strawBed));
        hide(new ItemStack(PItems.fireClay));
        hide(new ItemStack(PItems.material.get("fire_brick")));
        hide(new ItemStack(PBlocks.fireBricks));
        hide(PItems.unfired.stack("fire_brick", 1));
    }

    private static void hide(ItemStack stack) {
        if (Recipes.isStandIn(stack)) API.hideItem(stack);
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
