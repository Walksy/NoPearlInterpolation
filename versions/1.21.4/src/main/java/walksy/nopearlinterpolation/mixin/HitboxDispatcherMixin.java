package walksy.nopearlinterpolation.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import walksy.nopearlinterpolation.handler.FakeHandler;

@Mixin(EntityRenderDispatcher.class)
public abstract class HitboxDispatcherMixin {

    @WrapOperation(method = "render(Lnet/minecraft/world/entity/Entity;DDDFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/EntityRenderer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;renderHitbox(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/entity/Entity;FFFF)V"))
    private void shiftHitbox(final PoseStack poseStack, final VertexConsumer consumer, final Entity entity, final float delta, final float red, final float green, final float blue, final Operation<Void> original) {
        final Vec3 shift = FakeHandler.hitboxShift(entity, delta);
        poseStack.pushPose();
        poseStack.translate(shift.x, shift.y, shift.z);
        original.call(poseStack, consumer, entity, delta, red, green, blue);
        poseStack.popPose();
    }
}
