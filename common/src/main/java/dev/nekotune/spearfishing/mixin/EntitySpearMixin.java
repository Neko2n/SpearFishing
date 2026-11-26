package dev.nekotune.spearfishing.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.nekotune.spearfishing.shared.logic.SpearBehavior;

import net.minecraft.world.entity.Entity;

/**
 * Lets thrown spears carry any number of skewered entities and items.
 *
 * @see SpearBehavior
 */
@Mixin(Entity.class)
public abstract class EntitySpearMixin {

    @Inject(method = "canAddPassenger", at = @At("HEAD"), cancellable = true)
    private void spearfishing$canCarry(final Entity passenger, final CallbackInfoReturnable<Boolean> cir) {
        if (SpearBehavior.isThrownSpear((Entity) (Object) this)) {
            cir.setReturnValue(SpearBehavior.canCarry(passenger));
        }
    }

    @Inject(method = "getPassengersRidingOffset", at = @At("HEAD"), cancellable = true)
    private void spearfishing$skewerAtCenter(final CallbackInfoReturnable<Double> cir) {
        if (SpearBehavior.isThrownSpear((Entity) (Object) this)) {
            cir.setReturnValue(0.0D);
        }
    }

    @Inject(method = "removePassenger", at = @At("TAIL"))
    private void spearfishing$onPassengerRemoved(final Entity passenger, final CallbackInfo ci) {
        if (SpearBehavior.isThrownSpear((Entity) (Object) this)) {
            SpearBehavior.onPassengerRemoved(passenger);
        }
    }
}
