package walksy.nopearlinterpolation.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import walksy.nopearlinterpolation.handler.FakeHandler;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void hideFakeShadow(final CallbackInfo ci, @Local(argsOnly = true) final Entity entity) {
        if (FakeHandler.hasBodyOffset(entity)) {
            ci.cancel();
        }
    }
}
