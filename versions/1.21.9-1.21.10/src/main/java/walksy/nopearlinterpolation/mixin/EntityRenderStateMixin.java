package walksy.nopearlinterpolation.mixin;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import walksy.nopearlinterpolation.hitbox.HitboxShift;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements HitboxShift {

    @Unique
    private Vec3 hitboxShift = Vec3.ZERO;

    @Override
    public Vec3 nopearlinterpolation$getHitboxShift() {
        return this.hitboxShift;
    }

    @Override
    public void nopearlinterpolation$setHitboxShift(final Vec3 shift) {
        this.hitboxShift = shift;
    }
}
