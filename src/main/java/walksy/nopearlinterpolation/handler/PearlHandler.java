package walksy.nopearlinterpolation.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.Vec3;
import walksy.nopearlinterpolation.config.NoPearlInterpolationConfig;
import walksy.nopearlinterpolation.util.Interpolation;

import java.util.ArrayList;
import java.util.List;

public class PearlHandler {

    private static final double LANDING_RADIUS_SQR = 25.0;
    private static final double MIN_DISTANCE_SQR = 1.0;
    private static final double OWNER_MIN_DISTANCE_SQR = 1.0E-4;
    private static final double TELEPORT_DISTANCE_SQR = 64.0;
    private static final int LANDING_LIFE_TIME = 20;
    private static final int FLIGHT_LIFE_TIME = 200;
    private static final List<PearlLanding> landings = new ArrayList<>();

    public static void onEntitiesRemoved(final ClientboundRemoveEntitiesPacket packet) {
        final Minecraft client = Minecraft.getInstance();
        if (!NoPearlInterpolationConfig.modEnabled || client.level == null) {
            return;
        }
        packet.getEntityIds().forEach(id -> {
            if (client.level.getEntity(id) instanceof final ThrownEnderpearl pearl) {
                final Entity owner = pearl.getOwner();
                if (owner == null || owner instanceof AbstractClientPlayer && owner != client.player) {
                    landings.add(new PearlLanding((AbstractClientPlayer) owner, pearl.position()));
                }
            }
        });
    }

    public static void update() {
        if (landings.isEmpty()) {
            return;
        }
        final Minecraft client = Minecraft.getInstance();
        if (!NoPearlInterpolationConfig.modEnabled || client.level == null) {
            landings.clear();
            return;
        }
        landings.removeIf(landing -> apply(client, landing));
    }

    public static void tick() {
        update();
        landings.removeIf(landing -> landing.tickAge(landing.getOwner() != null ? FLIGHT_LIFE_TIME : LANDING_LIFE_TIME));
    }

    private static boolean apply(final Minecraft client, final PearlLanding landing) {
        if (landing.getOwner() != null) {
            return apply(landing, landing.getOwner());
        }
        for (final AbstractClientPlayer player : client.level.players()) {
            if (player != client.player && apply(landing, player)) {
                return true;
            }
        }
        return false;
    }

    private static boolean apply(final PearlLanding landing, final AbstractClientPlayer player) {
        if (player.isRemoved() || !Interpolation.isActive(player)) {
            return false;
        }
        final Vec3 target = Interpolation.target(player);
        final double distance = target.distanceToSqr(player.position());
        final boolean owner = landing.getOwner() == player;
        if (owner && target.equals(landing.getOwnerTarget())) {
            return false;
        }
        if (distance < (owner ? OWNER_MIN_DISTANCE_SQR : MIN_DISTANCE_SQR)) {
            return false;
        }
        final boolean landed = landing.getAge() <= LANDING_LIFE_TIME && target.distanceToSqr(landing.getPosition()) <= LANDING_RADIUS_SQR;
        final boolean teleported = owner && distance >= TELEPORT_DISTANCE_SQR;
        if (!landed && !teleported) {
            return false;
        }
        FakeHandler.add(player, target);
        return true;
    }
}
