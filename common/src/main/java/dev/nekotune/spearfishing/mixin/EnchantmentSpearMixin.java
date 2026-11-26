package dev.nekotune.spearfishing.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.nekotune.spearfishing.shared.logic.SpearBehavior;
import dev.nekotune.spearfishing.shared.logic.SpearEnchantments;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Allows extra enchantments (Loyalty and Piercing) to be applied to spears.
 * 
 * @see SpearEnchantments
 */
@Mixin(Enchantment.class)
public abstract class EnchantmentSpearMixin {

    @Inject(method = "canEnchant", at = @At("HEAD"), cancellable = true)
    private void spearfishing$canEnchantSpear(final ItemStack stack, final CallbackInfoReturnable<Boolean> cir) {
        final Enchantment enchantment = (Enchantment) (Object) this;
        if (SpearBehavior.isSpear(stack) && SpearEnchantments.alwaysPermitted(enchantment)) {
            cir.setReturnValue(true);
        }
    }
}
