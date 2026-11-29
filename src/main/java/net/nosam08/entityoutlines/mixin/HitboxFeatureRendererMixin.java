package net.nosam08.entityoutlines.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.entity.state.HitboxRenderState;
import net.minecraft.client.renderer.feature.HitboxFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.nosam08.entityoutlines.EntityOutlinesClient;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HitboxFeatureRenderer.class)
public class HitboxFeatureRendererMixin {
    @Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
    private static void entityoutlines$hideEyeBox(
        PoseStack pose, VertexConsumer consumer, HitboxRenderState hitbox, CallbackInfo ci
    ) {
        if (EntityOutlinesClient.CONFIG.enabled && EntityOutlinesClient.CONFIG.hideVanillaDebugExtras
            && hitbox.red() == 1.0f && hitbox.green() == 0.0f && hitbox.blue() == 0.0f) {
            ci.cancel();
        }
    }

    @Redirect(method = "renderHitboxesAndViewVector", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/ShapeRenderer;renderVector(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Vector3f;Lnet/minecraft/world/phys/Vec3;I)V"))
    private static void entityoutlines$hideLookVector(
        PoseStack pose, VertexConsumer consumer, Vector3f origin, Vec3 vector, int color
    ) {
        if (!EntityOutlinesClient.CONFIG.enabled || !EntityOutlinesClient.CONFIG.hideVanillaDebugExtras) {
            ShapeRenderer.renderVector(pose, consumer, origin, vector, color);
        }
    }
}
