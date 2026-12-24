package com.ntnewhorizons.primordium.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

import com.ntnewhorizons.primordium.Primordium;

public class BlockPrim extends Block {

    public BlockPrim(String name, Material material) {
        super(material);
        setBlockName(Primordium.MODID + "." + name);
        setBlockTextureName(Primordium.MODID + ":" + name);
        setCreativeTab(Primordium.TAB);
    }
}
