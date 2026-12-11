package dev.nekotune.spearfishing.shared.definition.entity.projectile;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import dev.nekotune.spearfishing.shared.config.SpearFishingConfig;
import dev.nekotune.spearfishing.shared.registry.content.ModEntityTypes;
import dev.nekotune.spearfishing.shared.registry.content.ModItems;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A thrown spear that's attached to its owner by a lead.
 * Crouching "retracts" the harpoon, pulling it and any attached entities back
 * to the owner.
 */
public class ThrownHarpoon extends ThrownSpear {

    private static final EntityDataAccessor<Integer> ID_OWNER = SynchedEntityData.defineId(ThrownHarpoon.class,
            EntityDataSerializers.INT);

    private static final int NO_OWNER = -1;

    private boolean isLeashBroken = false;
    private boolean isRetracting = false;
    private int retractSoundCooldownTicks = 0;
    public int clientSideRetractTickCount = 0;

    public ThrownHarpoon(final EntityType<? extends ThrownHarpoon> type, final Level level) {
        super(type, level);
    }

    public ThrownHarpoon(final float throwDamage, final Level level,
            final double x, final double y, final double z, final ItemStack pickupItemStack) {
        super(ModEntityTypes.THROWN_HARPOON.get(), throwDamage, level, x, y, z, pickupItemStack);
    }

    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ID_OWNER, NO_OWNER);
    }

    @Override
    public void setOwner(final @Nullable Entity owner) {
        super.setOwner(owner);
        this.entityData.set(ID_OWNER, owner == null ? NO_OWNER : owner.getId());
    }

    @Override
    public @Nullable Entity getOwner() {
        if (!this.level().isClientSide)
            return super.getOwner();
        final int id = this.entityData.get(ID_OWNER);
        return id == NO_OWNER ? null : this.level().getEntity(id);
    }

    /**
     * @return Whether the leash between the harpoon and its owner is broken.
     */
    public boolean isLeashBroken() {
        return this.isLeashBroken;
    }

    @Override
    protected void doPostHurtEffects(final LivingEntity target) {
        super.doPostHurtEffects(target);
        if (target.getVehicle() != this) {
            this.startRiding(target);
        }
    }

    @Override
    public void tick() {
        final Entity owner = this.getOwner();
        if (owner == null || owner.level() != this.level()
                || this.stretchFactor() >= 1D)
            this.breakLeash();

        // Pull the harpoon back to the player when stretched out
        final double stretchPull = Mth.sqrt((float) Math.max(0D, this.stretchFactor() - 0.5D));
        if (stretchPull > 0D) {
            final Vec3 toOwner = owner.getEyePosition().subtract(this.position());
            final double retractForce = 0.05D * stretchPull * 2f;
            this.setDeltaMovement(this.getDeltaMovement()
                    .add(toOwner.normalize().scale(retractForce)));
        }

        this.tickRetract();
        super.tick();
    }

    /**
     * @return The amount that the harpoon's leash is "stretched".
     *         This is the ratio of the distance from its owner over the maximum
     *         stretch distance.
     *         If the value is >= 1, the harpoon is stretched beyond its maximum
     *         distance.
     */
    public double stretchFactor() {
        if (this.isLeashBroken())
            return 0D;
        final Entity owner = this.getOwner();
        if (owner == null)
            return 0D;
        final double maxDist = SpearFishingConfig.MAX_HARPOON_DISTANCE.get();
        if (maxDist == 0D)
            return 0D;
        final double dist = owner.position().distanceTo(this.position());
        return dist / maxDist;
    }

    /**
     * Breaks the harpoon's leash, preventing it from retracting to its owner.
     */
    public void breakLeash() {
        if (this.isLeashBroken())
            return;
        this.isLeashBroken = true;
        this.playSound(SoundEvents.LEASH_KNOT_BREAK, 10.0F, 1.0F);
    }

    /**
     * Retraction logic
     */
    protected void tickRetract() {
        if (this.retractSoundCooldownTicks > 0)
            this.retractSoundCooldownTicks--;

        final boolean wasRetracting = this.isRetracting;
        final Entity owner = this.getOwner();
        this.isRetracting = owner != null && this.shouldRetract();
        if (!this.isRetracting) {
            if (wasRetracting) {
                this.setNoPhysics(false);
            }
            this.clientSideRetractTickCount = 0;
            return;
        }

        if (!wasRetracting) {
            this.setDeltaMovement(Vec3.ZERO);
        }
        this.inGround = false;

        final boolean hasPhysics = SpearFishingConfig.HARPOON_PHYSICS.get();
        this.setNoPhysics(!hasPhysics);

        final Entity pullTarget = this.getRootVehicle();
        final double retractSpeed = SpearFishingConfig.HARPOON_RETRACT_SPEED.get();
        final Vec3 toOwner = owner.getEyePosition().subtract(this.position());
        final double retractForce = 0.05D * retractSpeed * (1D + this.stretchFactor());
        Vec3 velocity = pullTarget.getDeltaMovement()
                .scale(0.95D)
                .add(toOwner.normalize().scale(retractForce));
        if (hasPhysics) {
            if (pullTarget == this) {
                velocity = Entity.collideBoundingBox(pullTarget, velocity,
                        AABB.ofSize(this.position(), 0.01D, 0.01D, 0.01D), this.level(), List.of());
            }
            if (pullTarget.isInWater() && toOwner.y() > 0D) {
                velocity = velocity.add(new Vec3(0f, this.getGravity(), 0f));
            }
        }
        pullTarget.setDeltaMovement(velocity);

        if (this.clientSideRetractTickCount == 0
                && this.retractSoundCooldownTicks == 0) {
            this.playSound(SoundEvents.LEASH_KNOT_PLACE, 10.0F, 1.0F);
            this.retractSoundCooldownTicks = 10;
        }
        this.clientSideRetractTickCount++;
    }

    @Override
    protected void onHitBlock(final BlockHitResult result) {
        if (!this.isRetracting) {
            super.onHitBlock(result);
        }
    }

    @Override
    public void playerTouch(final Player player) {
        if (!this.isRetracting) {
            super.playerTouch(player);
        } else if (!this.level().isClientSide
                && this.ownedBy(player)
                && this.tryPickup(player)) {
            player.take(this, 1);
            this.discard();
        }
    }

    /**
     * @return Whether the harpoon should retract towards its owner.
     */
    public boolean shouldRetract() {
        if (this.isLeashBroken())
            return false;
        final @Nullable Entity owner = this.getOwner();
        return owner != null && owner.isShiftKeyDown();
    }

    @Override
    protected boolean isFlying() {
        return !this.isRetracting && super.isFlying();
    }

    @Nullable
    @Override
    protected EntityHitResult findHitEntity(final Vec3 startVec, final Vec3 endVec) {
        return !this.isFlying() ? null : super.findHitEntity(startVec, endVec);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return ModItems.HARPOON.get().getDefaultInstance();
    }
}
