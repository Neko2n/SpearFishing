package dev.nekotune.spearfishing.client.render.entity;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.nekotune.spearfishing.shared.definition.entity.projectile.ThrownHarpoon;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

/**
 * Custom ThrownSpearRenderer which renders a leash between the spear
 * and its owner.
 */
public class ThrownHarpoonRenderer<T extends ThrownHarpoon> extends ThrownSpearRenderer<T> {

    private static final int STEPS = 24;
    private static final float WIDTH = 0.025F;
    private static final double TAIL_OFFSET = 0.5;

    public ThrownHarpoonRenderer(final Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(final T harpoon, final Frustum frustum,
            final double camX, final double camY, final double camZ) {
        if (super.shouldRender(harpoon, frustum, camX, camY, camZ))
            return true;
        final Entity owner = harpoon.getOwner();
        return owner != null && frustum.isVisible(
                harpoon.getBoundingBoxForCulling().minmax(owner.getBoundingBoxForCulling()));
    }

    @Override
    public void render(final T harpoon, final float yaw, final float partialTick,
            final PoseStack poseStack, final MultiBufferSource buffer, final int packedLight) {
        super.render(harpoon, yaw, partialTick, poseStack, buffer, packedLight);
        final Entity owner = harpoon.getOwner();
        if (owner != null && !harpoon.isLeashBroken()) {
            ThrownHarpoonRenderer.renderLeash(harpoon, owner, partialTick, poseStack, buffer);
        }
    }

    private static void renderLeash(final ThrownHarpoon harpoon, final Entity owner,
            final float partialTick, final PoseStack poseStack,
            final MultiBufferSource buffer) {

        final float yRot = Mth.lerp(partialTick, harpoon.yRotO, harpoon.getYRot()) * Mth.DEG_TO_RAD;
        final float xRot = Mth.lerp(partialTick, harpoon.xRotO, harpoon.getXRot()) * Mth.DEG_TO_RAD;
        final Vec3 tail = new Vec3(Mth.sin(yRot) * Mth.cos(xRot), Mth.sin(xRot), Mth.cos(yRot) * Mth.cos(xRot))
                .scale(-TAIL_OFFSET);

        final Vec3 start = harpoon.getPosition(partialTick).add(tail);
        final Vec3 delta = owner.getRopeHoldPosition(partialTick).subtract(start);
        final float dx = (float) delta.x;
        final float dy = (float) delta.y;
        final float dz = (float) delta.z;

        final float scale = Mth.invSqrt(Math.max(dx * dx + dz * dz, 1.0E-6F)) * WIDTH / 2.0F;
        final float px = dz * scale;
        final float pz = dx * scale;

        final Level level = harpoon.level();
        final BlockPos from = BlockPos.containing(harpoon.getEyePosition(partialTick));
        final BlockPos to = BlockPos.containing(owner.getEyePosition(partialTick));
        final int block0 = level.getBrightness(LightLayer.BLOCK, from);
        final int block1 = level.getBrightness(LightLayer.BLOCK, to);
        final int sky0 = level.getBrightness(LightLayer.SKY, from);
        final int sky1 = level.getBrightness(LightLayer.SKY, to);

        poseStack.pushPose();
        poseStack.translate(tail.x, tail.y, tail.z);
        final VertexConsumer vc = buffer.getBuffer(RenderType.leash());
        final Matrix4f pose = poseStack.last().pose();

        final double tension = harpoon.shouldRetract() ? 1D : Math.min(1D, harpoon.stretchFactor());
        for (int n = 0; n <= STEPS * 2 + 1; n++) {
            final boolean back = n > STEPS;
            final int i = back ? STEPS * 2 + 1 - n : n;
            final float t = (float) i / STEPS;
            final float x = dx * t;
            final float sag = dy > 0.0F ? dy * t * t : dy - dy * (1.0F - t) * (1.0F - t);
            final float y = Mth.lerp((float) tension, sag, dy * t);
            final float z = dz * t;
            final int light = LightTexture.pack(
                    (int) Mth.lerp(t, block0, block1), (int) Mth.lerp(t, sky0, sky1));
            final float shade = i % 2 == (back ? 1 : 0) ? 0.7F : 1.0F;
            final float r = 0.5F * shade;
            final float g = 0.4F * shade;
            final float b = 0.3F * shade;
            vc.addVertex(pose, x - px, y + (back ? 0.0F : WIDTH), z + pz).setColor(r, g, b, 1.0F).setLight(light);
            vc.addVertex(pose, x + px, y + (back ? WIDTH : 0.0F), z - pz).setColor(r, g, b, 1.0F).setLight(light);
        }
        poseStack.popPose();
    }
}
