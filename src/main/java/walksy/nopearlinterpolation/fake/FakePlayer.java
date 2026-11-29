package walksy.nopearlinterpolation.fake;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import walksy.nopearlinterpolation.ghost.GhostModel;
import walksy.nopearlinterpolation.util.Interpolation;

public class FakePlayer {

    private static final double CAUGHT_UP_DISTANCE_SQR = 1.0E-4;
    private static final double MIN_REMAINING = 1.0E-6;
    private static final int MAX_AGE = 100;
    private final AbstractClientPlayer player;
    private final GhostModel ghost = new GhostModel();
    private Vec3 jump;
    private Vec3 previousJump;
    private int age;

    public FakePlayer(final AbstractClientPlayer player, final Vec3 target) {
        this.player = player;
        this.jump = target.subtract(player.position());
        this.previousJump = this.jump;
    }

    public boolean tick() {
        if (this.player.isRemoved() || this.player.level() != Minecraft.getInstance().level || ++this.age > MAX_AGE) {
            return true;
        }
        this.previousJump = this.jump;
        final Vec3 next = this.jump.scale(this.progress());
        this.jump = next.lengthSqr() < CAUGHT_UP_DISTANCE_SQR ? Vec3.ZERO : next;
        return this.previousJump.equals(Vec3.ZERO);
    }

    private double progress() {
        if (!Interpolation.isActive(this.player)) {
            return 0.0;
        }
        final Vec3 target = Interpolation.target(this.player);
        final double before = target.distanceTo(new Vec3(this.player.xOld, this.player.yOld, this.player.zOld));
        if (before < MIN_REMAINING) {
            return 1.0;
        }
        return Math.min(1.0, target.distanceTo(this.player.position()) / before);
    }

    public Vec3 remaining(final float delta) {
        return this.previousJump.lerp(this.jump, delta);
    }

    public Vec3 trueOffset(final float delta) {
        return this.remaining(delta);
    }

    public AbstractClientPlayer getPlayer() {
        return this.player;
    }

    public GhostModel getGhost() {
        return this.ghost;
    }
}
