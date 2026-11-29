package net.nosam08.entityoutlines.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MeshView;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;

/**
 * Wraps a {@link SubmitNodeCollector} for a targeted entity and emits depth-tested
 * wireframe outlines around its 3D model geometry alongside normal rendering.
 */
public class ModelOutlineSubmitNodeCollector implements SubmitNodeCollector {
    private static final Direction[] DIRECTIONS_WITH_NULL = new Direction[] {
        Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null
    };

    private final SubmitNodeCollector submitDelegate;
    private final OrderedSubmitNodeCollector delegate;
    private final int color;
    private final float lineWidth;
    private final RenderType outlineRenderType;

    public ModelOutlineSubmitNodeCollector(SubmitNodeCollector delegate, int color, float lineWidth) {
        this(delegate, delegate, color, lineWidth);
    }

    private ModelOutlineSubmitNodeCollector(
        SubmitNodeCollector submitDelegate,
        OrderedSubmitNodeCollector delegate,
        int color,
        float lineWidth
    ) {
        this.submitDelegate = submitDelegate;
        this.delegate = delegate;
        this.color = color;
        this.lineWidth = lineWidth;
        this.outlineRenderType = ARGB.alpha(color) < 255
            ? RenderTypes.linesTranslucent()
            : RenderTypes.linesDepthBias();
    }

    @Override
    public OrderedSubmitNodeCollector order(int order) {
        return new ModelOutlineSubmitNodeCollector(this.submitDelegate, this.submitDelegate.order(order), this.color, this.lineWidth);
    }

    @Override
    public <S> void submitModel(
        Model<? super S> model,
        S state,
        PoseStack poseStack,
        RenderType renderType,
        int lightCoords,
        int overlayCoords,
        int tintedColor,
        UvMapping uvMapping,
        int outlineColor
    ) {
        this.delegate.submitModel(model, state, poseStack, renderType, lightCoords, overlayCoords, tintedColor, uvMapping, outlineColor);
        if (shouldSkipRenderType(renderType)) {
            return;
        }
        this.delegate.submitCustomGeometry(poseStack, this.outlineRenderType, (pose, consumer) -> {
            PoseStack tempStack = new PoseStack();
            tempStack.last().set(pose);
            model.setupAnim(state);
            QuadEdgeCollector collector = new QuadEdgeCollector(consumer, this.color, this.lineWidth);
            model.renderToBuffer(tempStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, -1);
            collector.flush();
        });
    }

    @Override
    public void submitBlockModel(
        PoseStack poseStack,
        RenderType renderType,
        List<BlockStateModelPart> parts,
        int[] tintLayers,
        int lightCoords,
        int overlayCoords,
        int outlineColor
    ) {
        this.delegate.submitBlockModel(poseStack, renderType, parts, tintLayers, lightCoords, overlayCoords, outlineColor);
        if (!renderType.isOutline()) {
            submitBlockEdges(poseStack, parts, null);
        }
    }

    @Override
    public void submitBlockModel(
        PoseStack poseStack,
        Function<ChunkSectionLayer, RenderType> renderTypes,
        boolean translucent,
        List<BlockStateModelPart> parts,
        Mesh mesh,
        int[] tintLayers,
        int lightCoords,
        int overlayCoords,
        int outlineColor
    ) {
        this.delegate.submitBlockModel(
            poseStack, renderTypes, translucent, parts, mesh, tintLayers, lightCoords, overlayCoords, outlineColor
        );
        submitBlockEdges(poseStack, parts, mesh);
    }

    private void submitBlockEdges(PoseStack poseStack, List<BlockStateModelPart> parts, MeshView mesh) {
        this.delegate.submitCustomGeometry(poseStack, this.outlineRenderType, (pose, consumer) -> {
            QuadEdgeCollector collector = new QuadEdgeCollector(consumer, this.color, this.lineWidth);
            for (BlockStateModelPart part : parts) {
                for (Direction dir : DIRECTIONS_WITH_NULL) {
                    for (BakedQuad quad : part.getQuads(dir)) {
                        collector.emitBakedQuad(pose, quad);
                    }
                }
            }
            if (mesh != null) {
                mesh.forEach(quad -> collector.emitMeshQuad(pose, quad));
            }
            collector.flush();
        });
    }

    @Override
    public void submitItem(
        PoseStack poseStack,
        ItemDisplayContext displayContext,
        int lightCoords,
        int overlayCoords,
        int outlineColor,
        int[] tintLayers,
        ItemQuads quads,
        ItemStackRenderState.FoilType foilType
    ) {
        this.delegate.submitItem(poseStack, displayContext, lightCoords, overlayCoords, outlineColor, tintLayers, quads, foilType);
        submitItemEdges(poseStack, quads, null);
    }

    @Override
    public void submitItem(
        PoseStack poseStack,
        ItemDisplayContext displayContext,
        int lightCoords,
        int overlayCoords,
        int outlineColor,
        int[] tintLayers,
        ItemQuads quads,
        MeshView mesh,
        ItemStackRenderState.FoilType foilType
    ) {
        this.delegate.submitItem(
            poseStack, displayContext, lightCoords, overlayCoords, outlineColor, tintLayers, quads, mesh, foilType
        );
        submitItemEdges(poseStack, quads, mesh);
    }

    private void submitItemEdges(PoseStack poseStack, ItemQuads quads, MeshView mesh) {
        List<BakedQuad> allQuads = quads.all();
        if (allQuads.isEmpty() && (mesh == null || mesh.size() == 0)) {
            return;
        }
        boolean isFlat2DItem = isFlat2DItem(allQuads);
        this.delegate.submitCustomGeometry(poseStack, this.outlineRenderType, (pose, consumer) -> {
            QuadEdgeCollector collector = new QuadEdgeCollector(consumer, this.color, this.lineWidth);
            for (BakedQuad quad : allQuads) {
                if (isFlat2DItem && isFullUnitXYQuad(quad)) {
                    continue;
                }
                collector.emitBakedQuad(pose, quad);
            }
            if (mesh != null) {
                mesh.forEach(quad -> collector.emitMeshQuad(pose, quad));
            }
            collector.flush();
        });
    }

    private static boolean isFlat2DItem(List<BakedQuad> quads) {
        if (quads.size() <= 2) {
            return false;
        }
        float minZ = Float.MAX_VALUE;
        float maxZ = -Float.MAX_VALUE;
        for (BakedQuad quad : quads) {
            for (int i = 0; i < 4; i++) {
                float z = quad.position(i).z();
                if (z < minZ) minZ = z;
                if (z > maxZ) maxZ = z;
            }
        }
        return (maxZ - minZ) <= 0.15f;
    }

    private static boolean isFullUnitXYQuad(BakedQuad quad) {
        float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE;
        float minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        float minZ = Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            var p = quad.position(i);
            if (p.x() < minX) minX = p.x();
            if (p.x() > maxX) maxX = p.x();
            if (p.y() < minY) minY = p.y();
            if (p.y() > maxY) maxY = p.y();
            if (p.z() < minZ) minZ = p.z();
            if (p.z() > maxZ) maxZ = p.z();
        }
        return (maxX - minX) >= 0.99f && (maxY - minY) >= 0.99f && (maxZ - minZ) < 0.001f;
    }

    @Override
    public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, CustomGeometryRenderer renderer) {
        this.delegate.submitCustomGeometry(poseStack, renderType, renderer);
        if (shouldSkipRenderType(renderType)) {
            return;
        }
        this.delegate.submitCustomGeometry(poseStack, this.outlineRenderType, (pose, consumer) -> {
            QuadEdgeCollector collector = new QuadEdgeCollector(consumer, this.color, this.lineWidth);
            renderer.render(pose, collector);
            collector.flush();
        });
    }

    private static boolean shouldSkipRenderType(RenderType renderType) {
        if (renderType == null) {
            return false;
        }
        String name = renderType.toString();
        return name.contains("glint") || name.contains("shadow") || name.contains("lines");
    }

    @Override
    public void submitShadow(PoseStack poseStack, float radius, List<EntityRenderState.ShadowPiece> pieces) {
        this.delegate.submitShadow(poseStack, radius, pieces);
    }

    @Override
    public void submitNameTag(
        PoseStack poseStack,
        Vec3 offset,
        int yOffset,
        Component text,
        boolean seeThrough,
        int backgroundColor,
        CameraRenderState cameraRenderState
    ) {
        this.delegate.submitNameTag(poseStack, offset, yOffset, text, seeThrough, backgroundColor, cameraRenderState);
    }

    @Override
    public void submitText(
        PoseStack poseStack,
        float x,
        float y,
        FormattedCharSequence text,
        boolean dropShadow,
        Font.DisplayMode displayMode,
        int backgroundColor,
        int packedLightCoords,
        int color,
        int outlineColor
    ) {
        this.delegate.submitText(poseStack, x, y, text, dropShadow, displayMode, backgroundColor, packedLightCoords, color, outlineColor);
    }

    @Override
    public void submitTextBackground(
        PoseStack poseStack,
        float x,
        float y,
        float width,
        float height,
        int backgroundColor,
        Font.DisplayMode displayMode,
        int packedLightCoords
    ) {
        this.delegate.submitTextBackground(poseStack, x, y, width, height, backgroundColor, displayMode, packedLightCoords);
    }

    @Override
    public void submitFlame(PoseStack poseStack, EntityRenderState state, Quaternionf rotation) {
        this.delegate.submitFlame(poseStack, state, rotation);
    }

    @Override
    public void submitLeash(PoseStack poseStack, EntityRenderState.LeashState leashState) {
        this.delegate.submitLeash(poseStack, leashState);
    }

    @Override
    public <S> void submitCrumblingOverlay(
        Model<? super S> model,
        S state,
        PoseStack poseStack,
        RenderType renderType,
        int lightCoords,
        int overlayCoords,
        int tintedColor,
        ModelFeatureRenderer.CrumblingOverlay crumblingOverlay
    ) {
        this.delegate.submitCrumblingOverlay(model, state, poseStack, renderType, lightCoords, overlayCoords, tintedColor, crumblingOverlay);
    }

    @Override
    public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState state, int outlineColor) {
        this.delegate.submitMovingBlock(poseStack, state, outlineColor);
        this.delegate.submitCustomGeometry(poseStack, this.outlineRenderType, (pose, consumer) -> {
            Minecraft client = Minecraft.getInstance();
            var blockState = state.blockState;
            var model = client.getModelManager().getBlockStateModelSet().get(blockState);
            var renderer = Renderer.get();
            var collector = new QuadEdgeCollector(consumer, this.color, this.lineWidth);
            var emitter = renderer.quadEmitter(quad -> collector.emitMeshQuad(pose, quad));
            renderer.altModelBlockRenderer(false, false, client.getBlockColors()).tesselateBlock(
                emitter, 0, 0, 0, state, state.blockPos, blockState, model, blockState.getSeed(state.randomSeedPos)
            );
            collector.flush();
        });
    }

    @Override
    public void submitBreakingBlockModel(PoseStack poseStack, List<BlockStateModelPart> parts, int progress, boolean isTranslucent) {
        this.delegate.submitBreakingBlockModel(poseStack, parts, progress, isTranslucent);
    }

    @Override
    public void submitBreakingBlockModel(
        PoseStack poseStack, List<BlockStateModelPart> parts, Mesh mesh, int progress, boolean isTranslucent
    ) {
        this.delegate.submitBreakingBlockModel(poseStack, parts, mesh, progress, isTranslucent);
    }

    @Override
    public <T extends SubmitNode> void submitCustom(SubmitRenderPhase<T> phase, T submit) {
        this.delegate.submitCustom(phase, submit);
    }

    @Override
    public void submitShapeOutline(PoseStack poseStack, VoxelShape shape, RenderType renderType, int color, float width, boolean isTranslucent) {
        this.delegate.submitShapeOutline(poseStack, shape, renderType, color, width, isTranslucent);
    }

    @Override
    public void submitQuadParticleGroup(QuadParticleRenderState state) {
        this.delegate.submitQuadParticleGroup(state);
    }

    @Override
    public void submitGizmoPrimitives(DrawableGizmoPrimitives.Group group, CameraRenderState cameraRenderState, boolean isTranslucent) {
        this.delegate.submitGizmoPrimitives(group, cameraRenderState, isTranslucent);
    }
}
