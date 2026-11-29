package walksy.nopearlinterpolation.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import walksy.nopearlinterpolation.handler.FakeHandler;
import walksy.nopearlinterpolation.hitbox.HitboxPass;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @ModifyReturnValue(method = "getPosition(F)Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"))
    private Vec3 shiftHitboxPosition(final Vec3 original, final float delta) {
        return HitboxPass.isActive() ? original.add(FakeHandler.hitboxOffset((Entity) (Object) this, delta)) : original;
    }
}
