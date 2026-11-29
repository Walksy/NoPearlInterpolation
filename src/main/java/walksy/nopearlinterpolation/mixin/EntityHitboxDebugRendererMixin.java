package walksy.nopearlinterpolation.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.util.debug.DebugValueAccess;
import org.spongepowered.asm.mixin.Mixin;
import walksy.nopearlinterpolation.hitbox.HitboxPass;

@Mixin(EntityHitboxDebugRenderer.class)
public abstract class EntityHitboxDebugRendererMixin {

    @WrapMethod(method = "emitGizmos")
    private void shiftHitboxes(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float delta, final Operation<Void> original) {
        HitboxPass.run(() -> original.call(camX, camY, camZ, debugValues, frustum, delta));
    }
}
