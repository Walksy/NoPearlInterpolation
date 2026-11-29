package walksy.nopearlinterpolation.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import walksy.nopearlinterpolation.ghost.GhostBufferRedirect;

@Mixin(MultiBufferSource.BufferSource.class)
public class BufferSourceMixin {

    @Inject(method = "getBuffer", at = @At("HEAD"), cancellable = true)
    private void redirectGhostBuffer(final RenderType renderType, final CallbackInfoReturnable<VertexConsumer> cir) {
        final VertexConsumer consumer = GhostBufferRedirect.redirect((MultiBufferSource.BufferSource) (Object) this, renderType);
        if (consumer != null) {
            cir.setReturnValue(consumer);
        }
    }
}
