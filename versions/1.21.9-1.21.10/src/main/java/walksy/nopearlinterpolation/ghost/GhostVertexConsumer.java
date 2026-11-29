package walksy.nopearlinterpolation.ghost;

import com.mojang.blaze3d.vertex.VertexConsumer;

public class GhostVertexConsumer implements VertexConsumer {

    private final VertexConsumer consumer;
    private final int alpha;

    public GhostVertexConsumer(final VertexConsumer consumer, final int alpha) {
        this.consumer = consumer;
        this.alpha = alpha;
    }

    @Override
    public VertexConsumer addVertex(final float x, final float y, final float z) {
        this.consumer.addVertex(x, y, z);
        return this;
    }

    @Override
    public void addVertex(final float x, final float y, final float z, final int color, final float u, final float v, final int overlay, final int light, final float normalX, final float normalY, final float normalZ) {
        this.consumer.addVertex(x, y, z, (color >>> 24) * this.alpha / 255 << 24 | color & 0xFFFFFF, u, v, overlay, light, normalX, normalY, normalZ);
    }

    @Override
    public VertexConsumer setColor(final int red, final int green, final int blue, final int alpha) {
        this.consumer.setColor(red, green, blue, alpha * this.alpha / 255);
        return this;
    }

    @Override
    public VertexConsumer setUv(final float u, final float v) {
        this.consumer.setUv(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(final int u, final int v) {
        this.consumer.setUv1(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv2(final int u, final int v) {
        this.consumer.setUv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer setNormal(final float x, final float y, final float z) {
        this.consumer.setNormal(x, y, z);
        return this;
    }
}
