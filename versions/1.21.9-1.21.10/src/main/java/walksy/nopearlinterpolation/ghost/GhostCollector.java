package walksy.nopearlinterpolation.ghost;

import com.mojang.blaze3d.vertex.PoseStack;
import main.walksy.lib.core.render.WLGeometry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HitboxesRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.util.List;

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
    public <S> void submitModel(final Model<? super S> model, final S state, final PoseStack poseStack, final RenderType renderType, final int lightCoords, final int overlayCoords, final int tintedColor, final TextureAtlasSprite sprite, final int outlineColor, final ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        final int color = this.color(tintedColor);
        this.submit(poseStack, renderType, (stack, buffer) -> {
            model.setupAnim(state);
            model.renderToBuffer(stack, sprite != null ? sprite.wrap(buffer) : buffer, lightCoords, overlayCoords, color);
        });
    }

    @Override
    public void submitModelPart(final ModelPart modelPart, final PoseStack poseStack, final RenderType renderType, final int lightCoords, final int overlayCoords, final TextureAtlasSprite sprite, final boolean sheeted, final boolean hasFoil, final int tintedColor, final ModelFeatureRenderer.CrumblingOverlay crumblingOverlay, final int outlineColor) {
        final int color = this.color(tintedColor);
        this.submit(poseStack, renderType, (stack, buffer) -> modelPart.render(stack, sprite != null ? sprite.wrap(buffer) : buffer, lightCoords, overlayCoords, color));
    }

    @Override
    public void submitItem(final PoseStack poseStack, final ItemDisplayContext displayContext, final int lightCoords, final int overlayCoords, final int outlineColor, final int[] tintLayers, final List<BakedQuad> quads, final RenderType renderType, final ItemStackRenderState.FoilType foilType) {
        this.submit(poseStack, renderType, (stack, buffer) -> {
            for (final BakedQuad quad : quads) {
                final int color = this.color(this.tint(tintLayers, quad.isTinted(), quad.tintIndex()));
                buffer.putBulkData(stack.last(), quad, (color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, (color >>> 24) / 255F, lightCoords, overlayCoords);
            }
        });
    }

    @Override
    public void submitHitbox(final PoseStack poseStack, final EntityRenderState renderState, final HitboxesRenderState hitboxesRenderState) {
    }

    @Override
    public void submitShadow(final PoseStack poseStack, final float radius, final List<EntityRenderState.ShadowPiece> pieces) {
    }

    @Override
    public void submitNameTag(final PoseStack poseStack, final Vec3 nameTagAttachment, final int offset, final Component name, final boolean seeThrough, final int lightCoords, final double distanceToCameraSq, final CameraRenderState camera) {
    }

    @Override
    public void submitText(final PoseStack poseStack, final float x, final float y, final FormattedCharSequence string, final boolean dropShadow, final Font.DisplayMode displayMode, final int lightCoords, final int color, final int backgroundColor, final int outlineColor) {
    }

    @Override
    public void submitFlame(final PoseStack poseStack, final EntityRenderState renderState, final Quaternionf rotation) {
    }

    @Override
    public void submitLeash(final PoseStack poseStack, final EntityRenderState.LeashState leashState) {
    }

    @Override
    public void submitBlock(final PoseStack poseStack, final BlockState blockState, final int lightCoords, final int overlayCoords, final int outlineColor) {
    }

    @Override
    public void submitMovingBlock(final PoseStack poseStack, final MovingBlockRenderState movingBlockRenderState) {
    }

    @Override
    public void submitBlockModel(final PoseStack poseStack, final RenderType renderType, final BlockStateModel model, final float red, final float green, final float blue, final int lightCoords, final int overlayCoords, final int outlineColor) {
    }

    @Override
    public void submitCustomGeometry(final PoseStack poseStack, final RenderType renderType, final SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer) {
        final RenderType type = GhostRenderType.of(renderType);
        if (type == null) {
            return;
        }
        this.collector.order(this.order).submitCustomGeometry(poseStack, type, (pose, buffer) -> GhostBufferRedirect.run(this.alpha, () -> customGeometryRenderer.render(pose, new GhostVertexConsumer(buffer, this.alpha))));
    }

    @Override
    public void submitParticleGroup(final SubmitNodeCollector.ParticleGroupRenderer particleGroupRenderer) {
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
