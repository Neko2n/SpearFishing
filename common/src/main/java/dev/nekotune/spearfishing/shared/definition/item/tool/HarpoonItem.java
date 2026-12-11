package dev.nekotune.spearfishing.shared.definition.item.tool;

import dev.nekotune.spearfishing.shared.definition.entity.projectile.ThrownHarpoon;
import dev.nekotune.spearfishing.shared.definition.entity.projectile.ThrownSpear;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

public class HarpoonItem extends SpearItem {

    public HarpoonItem(final Tier tier, final int attackDamageBonus,
            final float attackSpeed, final Properties properties) {
        super(tier, attackDamageBonus, attackSpeed, properties);
    }
    
    @Override
    public ThrownSpear asProjectile(final Level level, final Position pos, final ItemStack stack,
            final Direction direction) {
        return new ThrownHarpoon(throwDamage,
                level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
    }
}
