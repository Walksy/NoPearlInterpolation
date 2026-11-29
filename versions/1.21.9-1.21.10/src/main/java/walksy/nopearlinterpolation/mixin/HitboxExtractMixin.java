package walksy.nopearlinterpolation.mixin;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import walksy.nopearlinterpolation.handler.FakeHandler;
import walksy.nopearlinterpolation.hitbox.HitboxShift;

@Mixin(EntityRenderer.class)
public abstract class HitboxExtractMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void storeHitboxShift(final Entity entity, final EntityRenderState state, final float delta, final CallbackInfo ci) {
        ((HitboxShift) state).nopearlinterpolation$setHitboxShift(FakeHandler.hitboxShift(entity, delta));
    }
}
