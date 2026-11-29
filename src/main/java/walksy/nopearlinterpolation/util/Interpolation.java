package walksy.nopearlinterpolation.util;

import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class Interpolation {

    public static boolean isActive(final Player player) {
        final InterpolationHandler handler = player.getInterpolation();
        return handler != null && handler.hasActiveInterpolation();
    }

    public static Vec3 target(final Player player) {
        return player.getInterpolation().position();
    }

    private Interpolation() {
    }
}
