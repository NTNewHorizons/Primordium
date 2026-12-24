package com.ntnewhorizons.primordium.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.farm.Crop;

/** Metadata is the crop */
public class ItemSeeds extends ItemMulti {

    public ItemSeeds() {
        super("seeds", names());
    }

    private static String[] names() {
        String[] names = new String[Crop.values().length];
        for (int i = 0; i < names.length; i++) names[i] = Crop.values()[i].id();
        return names;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hx,
        float hy, float hz) {
        return Crop.plantSeed(Crop.values()[index(stack)], stack, player, world, x, y, z, side);
    }
}
