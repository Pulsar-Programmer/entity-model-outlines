package net.nosam08.entityoutlines.mixin;

import net.minecraft.client.Minecraft;
import net.nosam08.entityoutlines.EntityOutlinesClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Inject(method = "pick", at = @At("TAIL"))
    private void entityoutlines$pickArrow(float partialTick, CallbackInfo ci) {
        EntityOutlinesClient.updateArrowTarget((Minecraft) (Object) this, partialTick);
    }
}
