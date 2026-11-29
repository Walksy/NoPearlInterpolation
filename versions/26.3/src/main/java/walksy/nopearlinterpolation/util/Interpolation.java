package walksy.nopearlinterpolation.util;

import net.minecraft.core.PositionAndRotation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class Interpolation {

    public static boolean isActive(final Player player) {
        return player.getInterpolation().hasActiveInterpolation();
    }

    public static Vec3 target(final Player player) {
        final PositionAndRotation target = player.getInterpolation().target();
        return target != null ? target.position() : player.position();
    }

    private Interpolation() {
    }
}
