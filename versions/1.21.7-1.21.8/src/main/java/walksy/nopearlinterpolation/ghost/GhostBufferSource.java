package walksy.nopearlinterpolation.ghost;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

public class GhostBufferSource implements MultiBufferSource {

    private static final VertexConsumer EMPTY = VertexMultiConsumer.create(new VertexConsumer[0]);
    private final MultiBufferSource source;
    private final int alpha;

    public GhostBufferSource(final MultiBufferSource source, final int alpha) {
        this.source = source;
        this.alpha = alpha;
    }

    @Override
    public VertexConsumer getBuffer(final RenderType renderType) {
        final RenderType type = GhostRenderType.of(renderType);
        return type != null ? new GhostVertexConsumer(this.source.getBuffer(type), this.alpha) : EMPTY;
    }
}
