package dev.nekotune.spearfishing.shared.logic;

import java.util.List;
import java.util.Set;

import dev.nekotune.spearfishing.mixin.EnchantmentHelperSpearMixin;
import dev.nekotune.spearfishing.mixin.EnchantmentSpearMixin;

import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * @see EnchantmentSpearMixin
 * @see EnchantmentHelperSpearMixin
 */
public final class SpearEnchantments {

    private static final Set<Enchantment> EXTRA = Set.of(Enchantments.LOYALTY, Enchantments.PIERCING);

    private SpearEnchantments() {
    }

    /**
     * @return True if the enchantment can be added to any spear.
     */
    public static boolean alwaysPermitted(final Enchantment enchantment) {
        return EXTRA.contains(enchantment);
    }

    /**
     * Adds the extra spear enchantments to enchanting sources (eg. the enchanting
     * table) following the same rules as {@link EnchantmentHelper#getAvailableEnchantmentResults}.
     * 
     * @see EnchantmentHelperSpearMixin#spearfishing$addSpearEnchantments
     */
    public static void addAvailable(final List<EnchantmentInstance> results, final int power,
            final boolean allowTreasure) {
        for (final Enchantment enchantment : EXTRA) {
            if (enchantment.isTreasureOnly() && !allowTreasure || !enchantment.isDiscoverable())
                continue;
            if (results.stream().anyMatch(result -> result.enchantment == enchantment))
                continue;
            for (int level = enchantment.getMaxLevel(); level >= enchantment.getMinLevel(); level--) {
                if (power >= enchantment.getMinCost(level) && power <= enchantment.getMaxCost(level)) {
                    results.add(new EnchantmentInstance(enchantment, level));
                    break;
                }
            }
        }
    }
}
