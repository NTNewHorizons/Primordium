package com.ntnewhorizons.primordium.mixins.late;

import net.minecraft.inventory.IInventory;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.ntnewhorizons.primordium.recipe.Smelting;

/** Tinkers' slab furnace */
@Pseudo
@Mixin(targets = "tconstruct.tools.logic.FurnaceLogic", remap = false)
public abstract class MixinSlabFurnace {

    @Inject(method = "canSmelt()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void primordium$refuseIron(CallbackInfoReturnable<Boolean> cir) {
        if (Smelting.isTooHard(((IInventory) this).getStackInSlot(0))) cir.setReturnValue(false);
    }
}
