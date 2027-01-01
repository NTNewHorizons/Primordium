package com.ntnewhorizons.primordium.mixins.late;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.PMaterial;
import com.ntnewhorizons.primordium.item.ToolType;

/** The base of NTM's "The Martian" world type. Duna has no rocks, no grass for straw and no metal for the first saw */
@Pseudo
@Mixin(targets = "com.hbm.dim.duna.WorldGeneratorDuna", remap = false)
public abstract class MixinMartianBase {

    @Inject(
        method = "generateDuna",
        at = @At(
            value = "INVOKE",
            target = "Lcom/hbm/world/gen/nbt/NBTStructure;build(Lnet/minecraft/world/World;III)V",
            shift = At.Shift.AFTER),
        remap = false)
    private void primordium$stockCrate(World world, Random rand, int x, int z, CallbackInfo ci) {
        // the crate with the potatoes, the base is always built around 0 0
        for (int y = 1; y < 256; y++) {
            TileEntity tile = world.getTileEntity(11, y, 0);
            if (!(tile instanceof IInventory) || !primordium$has((IInventory) tile, Items.potato)) continue;
            IInventory crate = (IInventory) tile;
            primordium$add(crate, new ItemStack(PItems.rock, 32));
            primordium$add(crate, new ItemStack(PItems.straw, 64));
            primordium$add(
                crate,
                new ItemStack(
                    PItems.tools.get(PMaterial.COPPER)
                        .get(ToolType.SAW)));
            primordium$add(crate, new ItemStack(Items.bucket));
            primordium$add(crate, new ItemStack(Blocks.grass, 4));
            return;
        }
    }

    @Unique
    private static boolean primordium$has(IInventory crate, Item item) {
        for (int i = 0; i < crate.getSizeInventory(); i++) {
            ItemStack stack = crate.getStackInSlot(i);
            if (stack != null && stack.getItem() == item) return true;
        }
        return false;
    }

    @Unique
    private static void primordium$add(IInventory crate, ItemStack stack) {
        for (int i = 0; i < crate.getSizeInventory(); i++) if (crate.getStackInSlot(i) == null) {
            crate.setInventorySlotContents(i, stack);
            return;
        }
    }
}
