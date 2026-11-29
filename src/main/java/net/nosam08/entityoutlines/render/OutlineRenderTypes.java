package net.nosam08.entityoutlines.render;

import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

public final class OutlineRenderTypes {
    private static final Map<Integer, RenderType> LINES = new HashMap<>();

    private OutlineRenderTypes() {}

    public static RenderType lines(float width) {
        // The 1.21.10 line shader takes one width per draw call.
        int halfPixels = Math.clamp(Math.round(width * 2), 1, 20);
        return LINES.computeIfAbsent(halfPixels, value ->
            RenderType.create("entity_outlines_lines_" + value, 1536, RenderPipelines.LINES,
                RenderType.CompositeState.builder()
                    .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(value / 2.0)))
                    .setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
                    .setOutputState(RenderStateShard.ITEM_ENTITY_TARGET)
                    .createCompositeState(false)));
    }
}
