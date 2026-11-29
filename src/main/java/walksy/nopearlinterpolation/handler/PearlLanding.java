package walksy.nopearlinterpolation.handler;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import walksy.nopearlinterpolation.util.Interpolation;

public class PearlLanding {
    private final AbstractClientPlayer owner;
    private final Vec3 position;
    private final Vec3 ownerTarget;
    private int age;

    public PearlLanding(final AbstractClientPlayer owner, final Vec3 position) {
        this.owner = owner;
        this.position = position;
        this.ownerTarget = owner != null && Interpolation.isActive(owner) ? Interpolation.target(owner) : null;
    }

    public Vec3 getOwnerTarget() {
        return this.ownerTarget;
    }

    public AbstractClientPlayer getOwner() {
        return this.owner;
    }

    public Vec3 getPosition() {
        return this.position;
    }

    public int getAge() {
        return this.age;
    }

    public boolean tickAge(final int lifeTime) {
        return ++this.age > lifeTime;
    }
}
