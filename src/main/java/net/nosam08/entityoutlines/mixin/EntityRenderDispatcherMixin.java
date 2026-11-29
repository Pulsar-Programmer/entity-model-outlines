package net.nosam08.entityoutlines.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.nosam08.entityoutlines.EntityOutlinesClient;
import net.nosam08.entityoutlines.EntityRenderStateOutlineExt;
import net.nosam08.entityoutlines.render.ModelOutlineSubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {

    @Redirect(
        method = "submit",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"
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
}
