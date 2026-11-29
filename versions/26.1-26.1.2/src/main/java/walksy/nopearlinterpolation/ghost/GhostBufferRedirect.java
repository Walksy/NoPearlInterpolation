package walksy.nopearlinterpolation.ghost;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class GhostBufferRedirect {

    private static final VertexConsumer EMPTY = VertexMultiConsumer.create(new VertexConsumer[0]);
    private static int alpha = -1;

    private GhostBufferRedirect() {
    }

    public static void run(final int alpha, final Runnable action) {
        final int previous = GhostBufferRedirect.alpha;
        GhostBufferRedirect.alpha = alpha;
        try {
            action.run();
        } finally {
            GhostBufferRedirect.alpha = previous;
        }
    }

    public static VertexConsumer redirect(final MultiBufferSource.BufferSource source, final RenderType renderType) {
        if (alpha < 0 || source != Minecraft.getInstance().renderBuffers().bufferSource()) {
            return null;
        }
        final RenderType type = GhostRenderType.of(renderType);
        if (type == null) {
            return EMPTY;
        }
        final int current = alpha;
        alpha = -1;
        try {
            return new GhostVertexConsumer(source.getBuffer(type), current);
        } finally {
            alpha = current;
        }
    }
}
