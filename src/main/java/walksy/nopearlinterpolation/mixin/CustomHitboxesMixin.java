package walksy.nopearlinterpolation.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import walksy.nopearlinterpolation.handler.FakeHandler;

@Pseudo
@Mixin(targets = "walksy.customhitboxes.render.HitboxRenderer")
public abstract class CustomHitboxesMixin {

    @ModifyExpressionValue(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getPosition(F)Lnet/minecraft/world/phys/Vec3;", remap = true), remap = false, require = 0)
    private Vec3 shiftHitbox(final Vec3 original, @Local(argsOnly = true) final Entity entity, @Local(argsOnly = true) final float delta) {
        return original.add(FakeHandler.hitboxOffset(entity, delta));
    }

    @ModifyExpressionValue(method = "relativeBox", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getPosition(F)Lnet/minecraft/world/phys/Vec3;", remap = true), remap = false, require = 0)
    private static Vec3 shiftHitboxBox(final Vec3 original, @Local(argsOnly = true) final Entity entity, @Local(argsOnly = true) final float delta) {
        return original.add(FakeHandler.hitboxOffset(entity, delta));
    }
}
