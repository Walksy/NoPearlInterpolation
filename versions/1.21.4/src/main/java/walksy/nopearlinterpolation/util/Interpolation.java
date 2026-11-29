package walksy.nopearlinterpolation.util;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class Interpolation {

    public static boolean isActive(final Player player) {
        return !target(player).equals(player.position());
    }

    public static Vec3 target(final Player player) {
        return new Vec3(player.lerpTargetX(), player.lerpTargetY(), player.lerpTargetZ());
    }

    private Interpolation() {
    }
}
