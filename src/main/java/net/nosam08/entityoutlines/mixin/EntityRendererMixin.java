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
        ((EntityRenderStateOutlineExt) state).entityoutlines$setShouldOutline(
            EntityOutlinesClient.shouldHighlightModel(Minecraft.getInstance(), entity)
        );
    }
}
