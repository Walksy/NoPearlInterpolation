package walksy.nopearlinterpolation.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import walksy.nopearlinterpolation.handler.FakeHandler;

@Pseudo
@Mixin(targets = "org.polyfrost.polyhitbox.render.HitboxRenderer")
public abstract class PolyHitboxMixin {

    @WrapOperation(method = "drawEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(DDD)D", ordinal = 0, remap = true), remap = false, require = 0)
    private double shiftX(final double delta, final double from, final double to, final Operation<Double> original, @Local(argsOnly = true) final Entity entity) {
        return original.call(delta, from, to) + FakeHandler.hitboxOffset(entity, (float) delta).x;
    }

    @WrapOperation(method = "drawEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(DDD)D", ordinal = 1, remap = true), remap = false, require = 0)
    private double shiftY(final double delta, final double from, final double to, final Operation<Double> original, @Local(argsOnly = true) final Entity entity) {
        return original.call(delta, from, to) + FakeHandler.hitboxOffset(entity, (float) delta).y;
    }

    @WrapOperation(method = "drawEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(DDD)D", ordinal = 2, remap = true), remap = false, require = 0)
    private double shiftZ(final double delta, final double from, final double to, final Operation<Double> original, @Local(argsOnly = true) final Entity entity) {
        return original.call(delta, from, to) + FakeHandler.hitboxOffset(entity, (float) delta).z;
    }
}
