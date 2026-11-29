package walksy.nopearlinterpolation.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HitboxesRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import walksy.nopearlinterpolation.hitbox.HitboxShift;

@Mixin(EntityRenderDispatcher.class)
public abstract class HitboxDispatcherMixin {

    @WrapOperation(method = "render(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/EntityRenderer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;renderHitboxes(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/entity/state/HitboxesRenderState;Lnet/minecraft/client/renderer/MultiBufferSource;)V"))
    private void shiftHitbox(final EntityRenderDispatcher dispatcher, final PoseStack poseStack, final EntityRenderState state, final HitboxesRenderState hitboxes, final MultiBufferSource buffers, final Operation<Void> original) {
        final Vec3 shift = ((HitboxShift) state).nopearlinterpolation$getHitboxShift();
        poseStack.pushPose();
        poseStack.translate(shift.x, shift.y, shift.z);
        original.call(dispatcher, poseStack, state, hitboxes, buffers);
        poseStack.popPose();
    }
}
