package walksy.nopearlinterpolation.ghost;

import com.mojang.blaze3d.vertex.PoseStack;
import main.walksy.lib.api.render.WLGraphics3D;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

public class GhostModel {

    private static final int LIGHT = 15728880;
    private final CameraRenderState camera = new CameraRenderState();

    @SuppressWarnings({"rawtypes", "unchecked"})
    public void render(final AbstractClientPlayer player, final float delta, final PoseStack matrices, final WLGraphics3D sink, final int alpha) {
        final EntityRenderer renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        final EntityRenderState state = renderer.createRenderState(player, delta);
        state.nameTag = null;
        state.lightCoords = LIGHT;
        state.outlineColor = 0;
        final Vec3 offset = renderer.getRenderOffset(state);
        matrices.pushPose();
        matrices.translate(offset.x, offset.y, offset.z);
        renderer.submit(state, matrices, new GhostCollector(sink.collector(), alpha), this.camera);
        matrices.popPose();
    }
}
