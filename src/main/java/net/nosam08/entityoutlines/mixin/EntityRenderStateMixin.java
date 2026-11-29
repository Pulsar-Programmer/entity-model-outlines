package net.nosam08.entityoutlines.mixin;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.phys.AABB;
import net.nosam08.entityoutlines.EntityRenderStateOutlineExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements EntityRenderStateOutlineExt {

    @Unique
    private boolean entityoutlines$shouldOutline;

    @Unique
    private AABB entityoutlines$hitbox;

    @Override
    public boolean entityoutlines$shouldOutline() {
        return this.entityoutlines$shouldOutline;
    }

    @Override
    public void entityoutlines$setShouldOutline(boolean shouldOutline) {
        this.entityoutlines$shouldOutline = shouldOutline;
    }
    @Override
    public AABB entityoutlines$getHitbox() {
        return this.entityoutlines$hitbox;
    }

    @Override
    public void entityoutlines$setHitbox(AABB hitbox) {
        this.entityoutlines$hitbox = hitbox;
    }
}
