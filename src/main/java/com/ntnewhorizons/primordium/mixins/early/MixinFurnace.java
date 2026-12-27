package com.ntnewhorizons.primordium.mixins.early;

import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntityFurnace;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.ntnewhorizons.primordium.recipe.Smelting;

@Mixin(TileEntityFurnace.class)
public abstract class MixinFurnace {

    @Inject(method = "canSmelt", at = @At("HEAD"), cancellable = true)
    private void primordium$refuseIron(CallbackInfoReturnable<Boolean> cir) {
        if (Smelting.isTooHard(((IInventory) this).getStackInSlot(0))) cir.setReturnValue(false);
    }
}
