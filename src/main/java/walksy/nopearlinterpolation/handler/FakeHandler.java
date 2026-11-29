package walksy.nopearlinterpolation.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import walksy.nopearlinterpolation.config.NoPearlInterpolationConfig;
import walksy.nopearlinterpolation.fake.FakePlayer;

import java.util.ArrayList;
import java.util.List;

public class FakeHandler {

    private static final List<FakePlayer> fakes = new ArrayList<>();

    public static void add(final AbstractClientPlayer player, final Vec3 target) {
        fakes.remove(find(player));
        fakes.add(new FakePlayer(player, target));
    }

    public static void tick() {
        if (!NoPearlInterpolationConfig.modEnabled || Minecraft.getInstance().level == null) {
            fakes.clear();
            return;
        }
        fakes.removeIf(FakePlayer::tick);
    }

    public static boolean isFaked(final Entity entity) {
        return find(entity) != null;
    }

    public static boolean hasBodyOffset(final Entity entity) {
        final FakePlayer fake = find(entity);
        return fake != null && !bodyOffset(fake, 1F).equals(Vec3.ZERO);
    }

    public static Vec3 bodyOffset(final Entity entity, final float delta) {
        final FakePlayer fake = find(entity);
        return fake != null ? bodyOffset(fake, delta) : Vec3.ZERO;
    }

    public static Vec3 nameTagShift(final Entity entity, final float delta) {
        final FakePlayer fake = find(entity);
        if (fake == null) {
            return Vec3.ZERO;
        }
        final Vec3 nameTag = NoPearlInterpolationConfig.interpolateNameTag ? Vec3.ZERO : fake.trueOffset(delta);
        return nameTag.subtract(bodyOffset(fake, delta));
    }

    public static Vec3 hitboxOffset(final Entity entity, final float delta) {
        final FakePlayer fake = find(entity);
        return fake != null && !NoPearlInterpolationConfig.interpolateHitbox ? fake.trueOffset(delta) : Vec3.ZERO;
    }

    public static Vec3 hitboxShift(final Entity entity, final float delta) {
        return hitboxOffset(entity, delta).subtract(bodyOffset(entity, delta));
    }

    private static Vec3 bodyOffset(final FakePlayer fake, final float delta) {
        return NoPearlInterpolationConfig.ghostEnabled ? Vec3.ZERO : fake.trueOffset(delta);
    }

    private static FakePlayer find(final Entity entity) {
        if (fakes.isEmpty()) {
            return null;
        }
        for (final FakePlayer fake : fakes) {
            if (fake.getPlayer() == entity) {
                return fake;
            }
        }
        return null;
    }

    public static List<FakePlayer> getFakes() {
        return fakes;
    }
}
