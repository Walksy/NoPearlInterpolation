package walksy.nopearlinterpolation.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import walksy.nopearlinterpolation.ghost.GhostModel;
import walksy.nopearlinterpolation.handler.FakeHandler;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void renderFake(final CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) final Entity entity) {
        if (FakeHandler.isFaked(entity)) {
            cir.setReturnValue(true);
        }
    }

    @ModifyExpressionValue(method = "getPackedLightCoords", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getLightProbePosition(F)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 offsetLightProbe(final Vec3 original, @Local(argsOnly = true) final Entity entity, @Local(argsOnly = true) final float delta) {
        return original.add(FakeHandler.bodyOffset(entity, delta));
    }

    @Inject(method = "renderNameTag", at = @At("HEAD"), cancellable = true)
    private void hideGhostNameTag(final CallbackInfo ci) {
        if (GhostModel.isRendering()) {
            ci.cancel();
        }
    }

    @ModifyExpressionValue(method = "renderNameTag",at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityAttachments;getNullable(Lnet/minecraft/world/entity/EntityAttachment;IF)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 offsetNameTag(final Vec3 original, @Local(argsOnly = true) final Entity entity, @Local(argsOnly = true) final float delta) {
        return original != null ? original.add(FakeHandler.nameTagShift(entity, delta)) : null;
    }
}
