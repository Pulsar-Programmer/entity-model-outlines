package net.nosam08.entityoutlines.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HitboxesRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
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
    private final RenderType outlineRenderType;

    public ModelOutlineSubmitNodeCollector(SubmitNodeCollector delegate, int color, float lineWidth) {
        this(delegate, delegate, color, OutlineRenderTypes.lines(lineWidth));
    }

    private ModelOutlineSubmitNodeCollector(
        SubmitNodeCollector submitDelegate,
        OrderedSubmitNodeCollector delegate,
        int color,
        RenderType outlineRenderType
    ) {
        this.submitDelegate = submitDelegate;
        this.delegate = delegate;
        this.color = color;
        this.outlineRenderType = outlineRenderType;
    }

    @Override
    public OrderedSubmitNodeCollector order(int order) {
        return new ModelOutlineSubmitNodeCollector(this.submitDelegate, this.submitDelegate.order(order), this.color, this.outlineRenderType);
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
        TextureAtlasSprite sprite,
        int outlineColor,
        ModelFeatureRenderer.CrumblingOverlay crumblingOverlay
    ) {
        this.delegate.submitModel(model, state, poseStack, renderType, lightCoords, overlayCoords, tintedColor, sprite, outlineColor, crumblingOverlay);
        if (shouldSkipRenderType(renderType)) {
            return;
        }
        this.delegate.submitCustomGeometry(poseStack, this.outlineRenderType, (pose, consumer) -> {
            PoseStack tempStack = new PoseStack();
            tempStack.last().set(pose);
            model.setupAnim(state);
            QuadEdgeCollector collector = new QuadEdgeCollector(consumer, this.color);
            model.renderToBuffer(tempStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, -1);
            collector.flush();
        });
    }

    @Override
    public void submitModelPart(
        ModelPart modelPart,
        PoseStack poseStack,
        RenderType renderType,
        int lightCoords,
        int overlayCoords,
        TextureAtlasSprite sprite,
        boolean sheeted,
        boolean hasFoil,
        int tintedColor,
        ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
        int outlineColor
    ) {
        this.delegate.submitModelPart(modelPart, poseStack, renderType, lightCoords, overlayCoords, sprite,
            sheeted, hasFoil, tintedColor, crumblingOverlay, outlineColor);
        if (shouldSkipRenderType(renderType)) {
            return;
        }
        this.delegate.submitCustomGeometry(poseStack, this.outlineRenderType, (pose, consumer) -> {
            PoseStack tempStack = new PoseStack();
            tempStack.last().set(pose);
            QuadEdgeCollector collector = new QuadEdgeCollector(consumer, this.color);
            modelPart.render(tempStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, -1);
            collector.flush();
        });
    }

    @Override
    public void submitBlock(PoseStack poseStack, BlockState state, int lightCoords, int overlayCoords, int outlineColor) {
        this.delegate.submitBlock(poseStack, state, lightCoords, overlayCoords, outlineColor);
        if (state.getRenderShape() == RenderShape.MODEL) {
            submitBlockOutline(poseStack, Minecraft.getInstance().getBlockRenderer().getBlockModel(state), 42L);
        }
    }

    @Override
    public void submitBlockModel(
        PoseStack poseStack,
        RenderType renderType,
        BlockStateModel model,
        float red,
        float green,
        float blue,
        int lightCoords,
        int overlayCoords,
        int outlineColor
    ) {
        this.delegate.submitBlockModel(poseStack, renderType, model, red, green, blue, lightCoords, overlayCoords, outlineColor);
        submitBlockOutline(poseStack, model, 42L);
    }

    private void submitBlockOutline(PoseStack poseStack, BlockStateModel model, long seed) {
        this.delegate.submitCustomGeometry(poseStack, this.outlineRenderType, (pose, consumer) -> {
            QuadEdgeCollector collector = new QuadEdgeCollector(consumer, this.color);
            for (BlockModelPart part : model.collectParts(RandomSource.create(seed))) {
                for (Direction dir : DIRECTIONS_WITH_NULL) {
                    for (BakedQuad quad : part.getQuads(dir)) {
                        collector.emitBakedQuad(pose, quad);
                    }
                }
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
        List<BakedQuad> quads,
        RenderType renderType,
        ItemStackRenderState.FoilType foilType
    ) {
        this.delegate.submitItem(poseStack, displayContext, lightCoords, overlayCoords, outlineColor,
            tintLayers, quads, renderType, foilType);
        if (quads.isEmpty()) {
            return;
        }
        boolean isFlat2DItem = isFlat2DItem(quads);
        this.delegate.submitCustomGeometry(poseStack, this.outlineRenderType, (pose, consumer) -> {
            QuadEdgeCollector collector = new QuadEdgeCollector(consumer, this.color);
            for (BakedQuad quad : quads) {
                if (isFlat2DItem && isFullUnitXYQuad(quad)) {
                    continue;
                }
                collector.emitBakedQuad(pose, quad);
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
                float z = QuadEdgeCollector.coordinate(quad, i, 2);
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
            float x = QuadEdgeCollector.coordinate(quad, i, 0);
            float y = QuadEdgeCollector.coordinate(quad, i, 1);
            float z = QuadEdgeCollector.coordinate(quad, i, 2);
            if (x < minX) minX = x;
            if (x > maxX) maxX = x;
            if (y < minY) minY = y;
            if (y > maxY) maxY = y;
            if (z < minZ) minZ = z;
            if (z > maxZ) maxZ = z;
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
            QuadEdgeCollector collector = new QuadEdgeCollector(consumer, this.color);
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
    public void submitHitbox(PoseStack poseStack, EntityRenderState state, HitboxesRenderState hitboxes) {
        this.delegate.submitHitbox(poseStack, state, hitboxes);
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
        double distanceToCameraSq,
        CameraRenderState cameraRenderState
    ) {
        this.delegate.submitNameTag(poseStack, offset, yOffset, text, seeThrough, backgroundColor, distanceToCameraSq, cameraRenderState);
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
    public void submitFlame(PoseStack poseStack, EntityRenderState state, Quaternionf rotation) {
        this.delegate.submitFlame(poseStack, state, rotation);
    }

    @Override
    public void submitLeash(PoseStack poseStack, EntityRenderState.LeashState leashState) {
        this.delegate.submitLeash(poseStack, leashState);
    }

    @Override
    public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState state) {
        this.delegate.submitMovingBlock(poseStack, state);
        BlockState block = state.blockState;
        if (block.getRenderShape() == RenderShape.MODEL) {
            submitBlockOutline(poseStack, Minecraft.getInstance().getBlockRenderer().getBlockModel(block),
                block.getSeed(state.randomSeedPos));
        }
    }

    @Override
    public void submitParticleGroup(ParticleGroupRenderer renderer) {
        this.delegate.submitParticleGroup(renderer);
    }
}
