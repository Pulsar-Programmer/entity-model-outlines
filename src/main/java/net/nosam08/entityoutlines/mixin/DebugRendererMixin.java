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
        long fadeInMillis = Util.toMillis(client.options.chunkSectionFadeInTime().get());
        int color = ARGB.opaque(EntityOutlinesClient.CONFIG.hitboxColor.getRGB());
        float lineWidth = (float) EntityOutlinesClient.CONFIG.hitboxLineWidth;

        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity.isInvisible() || !EntityOutlinesClient.shouldHighlightHitbox(client, entity)) {
                continue;
            }
            float entityPartialTick = client.getDeltaTracker().getGameTimeDeltaPartialTick(
                !client.level.tickRateManager().isEntityFrozen(entity)
            );
            if (!client.levelExtractor.isEntityVisible(entity, frustum, camX, camY, camZ, entityPartialTick, fadeInMillis)) {
                continue;
            }
            Vec3 offset = entity.getPosition(entityPartialTick).subtract(entity.position());
            AABB box = entity.getBoundingBox().move(offset);
            Gizmos.cuboid(box, GizmoStyle.stroke(color, lineWidth));
        }
    }
}
