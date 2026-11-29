package net.nosam08.entityoutlines;

import net.minecraft.world.phys.AABB;

public interface EntityRenderStateOutlineExt {
    boolean entityoutlines$shouldOutline();

    void entityoutlines$setShouldOutline(boolean shouldOutline);

    AABB entityoutlines$getHitbox();

    void entityoutlines$setHitbox(AABB hitbox);
}
