package net.nosam08.entityoutlines.mixin;

import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nosam08.entityoutlines.EntityOutlinesClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityHitboxDebugRenderer.class)
public class EntityHitboxDebugRendererMixin {

    private static final int EYE_HEIGHT_BOX_COLOR = 0xFFFF0000; // -65536

    @Redirect(
        method = "showHitboxes",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/gizmos/Gizmos;cuboid(Lnet/minecraft/world/phys/AABB;Lnet/minecraft/gizmos/GizmoStyle;)Lnet/minecraft/gizmos/GizmoProperties;"
        )
    )
    private GizmoProperties entityoutlines$maybeHideEyeBox(AABB aabb, GizmoStyle style) {
        if (EntityOutlinesClient.CONFIG.enabled
            && EntityOutlinesClient.CONFIG.hideVanillaDebugExtras
            && style.stroke() == EYE_HEIGHT_BOX_COLOR) {
            return null;
        }
        return Gizmos.cuboid(aabb, style);
    }

    @Redirect(
        method = "showHitboxes",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/gizmos/Gizmos;arrow(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;I)Lnet/minecraft/gizmos/GizmoProperties;"
        )
    )
    private GizmoProperties entityoutlines$maybeHideDirectionArrow(Vec3 start, Vec3 end, int color) {
        if (EntityOutlinesClient.CONFIG.enabled && EntityOutlinesClient.CONFIG.hideVanillaDebugExtras && color == 0xFF0000FF) {
            return null;
        }
        return Gizmos.arrow(start, end, color);
    }
}
