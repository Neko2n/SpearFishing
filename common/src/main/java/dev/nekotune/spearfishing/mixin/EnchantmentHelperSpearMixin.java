package dev.nekotune.spearfishing.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.nekotune.spearfishing.shared.logic.SpearBehavior;
import dev.nekotune.spearfishing.shared.logic.SpearEnchantments;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

/**
 * Allows enchanting sources to apply extra enchantments (Loyalty and Piercing)
 * to spears.
 *
 * @see SpearEnchantments
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperSpearMixin {

    @Inject(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static void spearfishing$addSpearEnchantments(final int power, final ItemStack stack,
            final boolean allowTreasure, final CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        if (SpearBehavior.isSpear(stack)) {
            SpearEnchantments.addAvailable(cir.getReturnValue(), power, allowTreasure);
        }
    }
}
