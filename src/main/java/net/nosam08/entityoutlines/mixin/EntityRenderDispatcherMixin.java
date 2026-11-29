package net.nosam08.entityoutlines.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.AABB;
import net.nosam08.entityoutlines.EntityOutlinesClient;
import net.nosam08.entityoutlines.EntityRenderStateOutlineExt;
import net.nosam08.entityoutlines.render.ModelOutlineSubmitNodeCollector;
import net.nosam08.entityoutlines.render.OutlineRenderTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {

    @Redirect(
        method = "submit",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"
        )
    )
    private <S extends EntityRenderState> void entityoutlines$wrapSubmitWithOutline(
        EntityRenderer<?, S> renderer,
        S state,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        CameraRenderState cameraRenderState
    ) {
        if (((EntityRenderStateOutlineExt) state).entityoutlines$shouldOutline()) {
            int color = EntityOutlinesClient.CONFIG.outlineColor.getRGB();
            float lineWidth = (float) EntityOutlinesClient.CONFIG.outlineLineWidth;
            SubmitNodeCollector wrapped = new ModelOutlineSubmitNodeCollector(submitNodeCollector, color, lineWidth);
            renderer.submit(state, poseStack, wrapped, cameraRenderState);
            return;
        }
        renderer.submit(state, poseStack, submitNodeCollector, cameraRenderState);
    }

    @Inject(method = "submit", at = @At("TAIL"))
    private void entityoutlines$submitHitbox(
        EntityRenderState state, CameraRenderState camera, double x, double y, double z,
        PoseStack poseStack, SubmitNodeCollector collector, CallbackInfo ci
    ) {
        AABB box = ((EntityRenderStateOutlineExt) state).entityoutlines$getHitbox();
        int color = EntityOutlinesClient.CONFIG.hitboxColor.getRGB();
        if (box == null || ARGB.alpha(color) == 0) {
            return;
        }
        float width = (float) EntityOutlinesClient.CONFIG.hitboxLineWidth;
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        collector.submitCustomGeometry(poseStack, OutlineRenderTypes.lines(width), (pose, consumer) ->
            ShapeRenderer.renderLineBox(pose, consumer, box,
                ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), ARGB.alphaFloat(color)));
        poseStack.popPose();
    }
}
