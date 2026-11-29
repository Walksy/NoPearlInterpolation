package walksy.nopearlinterpolation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import main.walksy.lib.api.render.WLGraphics3D;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import walksy.nopearlinterpolation.config.NoPearlInterpolationConfig;
import walksy.nopearlinterpolation.fake.FakePlayer;
import walksy.nopearlinterpolation.handler.FakeHandler;

import java.util.List;

public class GhostRenderer {

    private static final double FADE_DISTANCE = 1.5;

    public static void render(final WLGraphics3D graphics) {
        final List<FakePlayer> fakes = FakeHandler.getFakes();
        final Minecraft client = Minecraft.getInstance();
        if (!NoPearlInterpolationConfig.ghostEnabled || fakes.isEmpty() || client.player == null) {
            return;
        }
        final PoseStack matrices = graphics.pose();
        final float delta = graphics.partialTick();
        final float opacity = NoPearlInterpolationConfig.ghostOpacity / 100F;
        final Vec3 camera = client.getEntityRenderDispatcher().camera.position();
        graphics.finish();
        for (final FakePlayer fake : fakes) {
            final AbstractClientPlayer player = fake.getPlayer();
            if (player.isInvisibleTo(client.player)) {
                continue;
            }
            final Vec3 offset = fake.trueOffset(delta);
            final float fade = (float) Math.min(1.0, fake.remaining(delta).length() / FADE_DISTANCE);
            final int alpha = Mth.clamp(Math.round(opacity * fade * 255F), 0, 255);
            if (alpha <= 0) {
                continue;
            }
            final double x = Mth.lerp(delta, player.xOld, player.getX()) + offset.x;
            final double y = Mth.lerp(delta, player.yOld, player.getY()) + offset.y;
            final double z = Mth.lerp(delta, player.zOld, player.getZ()) + offset.z;
            matrices.pushPose();
            matrices.translate(x - camera.x, y - camera.y, z - camera.z);
            fake.getGhost().render(player, delta, matrices, graphics, alpha);
            matrices.popPose();
        }
        graphics.finish();
    }
}
