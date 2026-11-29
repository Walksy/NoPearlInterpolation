package walksy.nopearlinterpolation.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import walksy.nopearlinterpolation.handler.FakeHandler;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @WrapOperation(method = "renderEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;render(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void renderFake(final EntityRenderDispatcher dispatcher, final Entity entity, final double x, final double y, final double z, final float yRot, final float delta, final PoseStack poseStack, final MultiBufferSource buffers, final int light, final Operation<Void> original) {
        final Vec3 offset = FakeHandler.bodyOffset(entity, delta);
        original.call(dispatcher, entity, x + offset.x, y + offset.y, z + offset.z, yRot, delta, poseStack, buffers, light);
    }
}
