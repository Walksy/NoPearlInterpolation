package walksy.nopearlinterpolation.ghost;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import main.walksy.lib.core.render.WLGeometry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GhostCollector implements SubmitNodeCollector {

    private static final int ORDER = 1000;
    private final SubmitNodeCollector collector;
    private final int alpha;
    private final int order;

    public GhostCollector(final SubmitNodeCollector collector, final int alpha) {
        this(collector, alpha, ORDER);
    }

    private GhostCollector(final SubmitNodeCollector collector, final int alpha, final int order) {
        this.collector = collector;
        this.alpha = alpha;
        this.order = order;
    }

    @Override
    public OrderedSubmitNodeCollector order(final int order) {
        return new GhostCollector(this.collector, this.alpha, ORDER + order);
    }

    @Override
    public <S> void submitModel(final Model<? super S> model, final S state, final PoseStack poseStack, final RenderType renderType, final int lightCoords, final int overlayCoords, final int tintedColor, final UvMapping uvMapping, final int outlineColor) {
        final int color = this.color(tintedColor);
        this.submit(poseStack, renderType, (stack, buffer) -> {
            model.setupAnim(state);
            model.renderToBuffer(stack, uvMapping != null ? uvMapping.wrap(buffer) : buffer, lightCoords, overlayCoords, color);
        });
    }

    @Override
    public void submitItem(final PoseStack poseStack, final ItemDisplayContext displayContext, final int lightCoords, final int overlayCoords, final int outlineColor, final int[] tintLayers, final ItemQuads quads, final ItemStackRenderState.FoilType foilType) {
        final Map<RenderType, List<BakedQuad>> groups = new LinkedHashMap<>();
        for (final BakedQuad quad : quads.all()) {
            groups.computeIfAbsent(quad.materialInfo().itemRenderType(), type -> new ArrayList<>()).add(quad);
        }
        groups.forEach((renderType, group) -> this.submit(poseStack, renderType, (stack, buffer) -> {
            final QuadInstance instance = new QuadInstance();
            instance.setLightCoords(lightCoords);
            instance.setOverlayCoords(overlayCoords);
            for (final BakedQuad quad : group) {
                instance.setColor(this.color(this.tint(tintLayers, quad.materialInfo().isTinted(), quad.materialInfo().tintIndex())));
                buffer.putBakedQuad(stack.last(), quad, instance);
            }
        }));
    }

    @Override
    public <S> void submitCrumblingOverlay(final Model<? super S> model, final S state, final PoseStack poseStack, final RenderType renderType, final int lightCoords, final int overlayCoords, final int tintedColor, final ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
    }

    @Override
    public void submitShadow(final PoseStack poseStack, final float radius, final List<EntityRenderState.ShadowPiece> pieces) {
    }

    @Override
    public void submitNameTag(final PoseStack poseStack, final Vec3 nameTagAttachment, final int offset, final Component name, final boolean seeThrough, final int lightCoords, final CameraRenderState camera) {
    }

    @Override
    public void submitText(final PoseStack poseStack, final float x, final float y, final FormattedCharSequence string, final boolean dropShadow, final Font.DisplayMode displayMode, final int lightCoords, final int color, final int backgroundColor, final int outlineColor) {
    }

    @Override
    public void submitTextBackground(final PoseStack poseStack, final float x0, final float y0, final float x1, final float y1, final int color, final Font.DisplayMode displayMode, final int lightCoords) {
    }

    @Override
    public void submitFlame(final PoseStack poseStack, final EntityRenderState renderState, final Quaternionf rotation) {
    }

    @Override
    public void submitLeash(final PoseStack poseStack, final EntityRenderState.LeashState leashState) {
    }

    @Override
    public void submitMovingBlock(final PoseStack poseStack, final MovingBlockRenderState movingBlockRenderState, final int outlineColor) {
    }

    @Override
    public void submitBlockModel(final PoseStack poseStack, final RenderType renderType, final List<BlockStateModelPart> parts, final int[] tintLayers, final int lightCoords, final int overlayCoords, final int outlineColor) {
    }

    @Override
    public void submitBreakingBlockModel(final PoseStack poseStack, final List<BlockStateModelPart> parts, final int progress, final boolean isBlockTranslucent) {
    }

    @Override
    public void submitShapeOutline(final PoseStack poseStack, final VoxelShape shape, final RenderType renderType, final int color, final float width, final boolean afterTerrain) {
    }

    @Override
    public void submitCustomGeometry(final PoseStack poseStack, final RenderType renderType, final SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer) {
        final RenderType type = GhostRenderType.of(renderType);
        if (type == null) {
            return;
        }
        this.collector.order(this.order).submitCustomGeometry(poseStack, type, (pose, buffer) -> customGeometryRenderer.render(pose, new GhostVertexConsumer(buffer, this.alpha)));
    }

    @Override
    public void submitQuadParticleGroup(final QuadParticleRenderState particles) {
    }

    @Override
    public void submitGizmoPrimitives(final DrawableGizmoPrimitives.Group group, final CameraRenderState camera, final boolean onTop) {
    }

    private void submit(final PoseStack poseStack, final RenderType renderType, final WLGeometry geometry) {
        final RenderType type = GhostRenderType.of(renderType);
        if (type == null) {
            return;
        }
        this.collector.order(this.order).submitCustomGeometry(poseStack, type, (pose, buffer) -> {
            final PoseStack stack = new PoseStack();
            stack.last().set(pose);
            geometry.emit(stack, buffer);
        });
    }

    private int color(final int color) {
        return (color >>> 24) * this.alpha / 255 << 24 | color & 0xFFFFFF;
    }

    private int tint(final int[] tintLayers, final boolean tinted, final int index) {
        return tinted && index >= 0 && index < tintLayers.length ? tintLayers[index] : -1;
    }
}
