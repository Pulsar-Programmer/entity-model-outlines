package net.nosam08.entityoutlines.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nosam08.entityoutlines.EntityOutlinesClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
public class DebugRendererMixin {

    @Inject(method = "emitGizmos", at = @At("TAIL"))
    private void entityoutlines$emitCustomHitboxes(
        Frustum frustum, double camX, double camY, double camZ, float partialTick, CallbackInfo ci
    ) {
        if (!EntityOutlinesClient.CONFIG.enabled || !EntityOutlinesClient.CONFIG.highlightHitbox) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            return;
        }
        Entity target = EntityOutlinesClient.getHighlightTarget(client);
        int color = EntityOutlinesClient.CONFIG.hitboxColor.getRGB();
        if (ARGB.alpha(color) == 0 || !EntityOutlinesClient.shouldHighlightHitbox(client, target)) {
            return;
        }

        Entity renderEntity = EntityOutlinesClient.getModelEntity(target);
        long fadeInMillis = Util.toMillis(client.options.chunkSectionFadeInTime().get());
        float entityPartialTick = client.getDeltaTracker().getGameTimeDeltaPartialTick(
            !client.level.tickRateManager().isEntityFrozen(renderEntity)
        );
        if (!client.levelExtractor.isEntityVisible(renderEntity, frustum, camX, camY, camZ, entityPartialTick, fadeInMillis)) {
            return;
        }
        Vec3 offset = target.getPosition(entityPartialTick).subtract(target.position());
        AABB box = target.getBoundingBox().move(offset);
        float lineWidth = (float) EntityOutlinesClient.CONFIG.hitboxLineWidth;
        Gizmos.cuboid(box, GizmoStyle.stroke(color, lineWidth));
    }
}
