package net.nosam08.entityoutlines.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.nosam08.entityoutlines.EntityOutlinesClient;
import net.nosam08.entityoutlines.EntityRenderStateOutlineExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void entityoutlines$markOutlineState(T entity, S state, float partialTick, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        EntityRenderStateOutlineExt outlineState = (EntityRenderStateOutlineExt) state;
        outlineState.entityoutlines$setShouldOutline(EntityOutlinesClient.shouldHighlightModel(client, entity));
        Entity target = EntityOutlinesClient.getHighlightTarget(client);
        outlineState.entityoutlines$setHitbox(EntityOutlinesClient.getModelEntity(target) == entity
            && EntityOutlinesClient.shouldHighlightHitbox(client, target)
            ? target.getBoundingBox().move(target.getPosition(partialTick)
                .subtract(target.position()).subtract(entity.getPosition(partialTick)))
            : null);
    }
}
