package walksy.nopearlinterpolation.ghost;

import com.mojang.blaze3d.vertex.PoseStack;
import main.walksy.lib.api.render.WLGraphics3D;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class GhostModel {

    private static final int LIGHT = 15728880;
    private static boolean rendering;

    public static boolean isRendering() {
        return rendering;
    }

    public void render(final AbstractClientPlayer player, final float delta, final PoseStack matrices, final WLGraphics3D sink, final int alpha) {
        final EntityRenderer<? super AbstractClientPlayer> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        final Vec3 offset = renderer.getRenderOffset(player, delta);
        matrices.pushPose();
        matrices.translate(offset.x, offset.y, offset.z);
        rendering = true;
        try {
            renderer.render(player, Mth.lerp(delta, player.yRotO, player.getYRot()), delta, matrices, new GhostBufferSource(sink.source(), alpha), LIGHT);
        } finally {
            rendering = false;
        }
        matrices.popPose();
    }
}
