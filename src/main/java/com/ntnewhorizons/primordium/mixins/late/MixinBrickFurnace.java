package com.ntnewhorizons.primordium.mixins.late;

import net.minecraft.inventory.IInventory;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.ntnewhorizons.primordium.recipe.Smelting;

/** NTM's bricked furnace */
@Pseudo
@Mixin(targets = "com.hbm.tileentity.machine.TileEntityFurnaceBrick", remap = false)
public abstract class MixinBrickFurnace {

    @Inject(method = "canSmelt()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void primordium$refuseIron(CallbackInfoReturnable<Boolean> cir) {
        if (Smelting.isTooHard(((IInventory) this).getStackInSlot(0))) cir.setReturnValue(false);
    }
}
