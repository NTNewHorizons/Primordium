package com.ntnewhorizons.primordium.item;

import net.minecraft.item.Item;

import com.ntnewhorizons.primordium.Primordium;

public class ItemPrim extends Item {

    public ItemPrim(String name) {
        setUnlocalizedName(Primordium.MODID + "." + name);
        setTextureName(Primordium.MODID + ":" + name);
        setCreativeTab(Primordium.TAB);
    }
}
