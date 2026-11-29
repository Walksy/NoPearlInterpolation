package walksy.nopearlinterpolation.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import walksy.nopearlinterpolation.handler.FakeHandler;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void offsetRenderState(final Entity entity, final EntityRenderState state, final float delta, final CallbackInfo ci) {
        final Vec3 offset = FakeHandler.bodyOffset(entity, delta);
        state.x += offset.x;
        state.y += offset.y;
        state.z += offset.z;
    }

    @Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
    private void offsetNameTag(final Entity entity, final float delta, final CallbackInfoReturnable<EntityRenderState> cir) {
        final EntityRenderState state = cir.getReturnValue();
        if (state.nameTagAttachment != null) {
            state.nameTagAttachment = state.nameTagAttachment.add(FakeHandler.nameTagShift(entity, delta));
        }
    }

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
}
