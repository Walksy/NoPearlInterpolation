package walksy.nopearlinterpolation.mixin;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import walksy.nopearlinterpolation.ghost.GhostRenderType;

@Mixin(targets = "net.minecraft.client.renderer.RenderType$CompositeRenderType")
public abstract class CompositeRenderTypeMixin implements GhostRenderType {

    @Shadow
    @Final
    private RenderType.CompositeState state;

    @Unique
    private RenderType ghostType;

    @Unique
    private boolean ghostTypeResolved;

    @Override
    public RenderType getGhostType() {
        if (!this.ghostTypeResolved) {
            this.ghostTypeResolved = true;
            final ResourceLocation texture = ((EmptyTextureStateShardInvoker) ((CompositeStateAccessor) (Object) this.state).nopearlinterpolation$getTextureState()).nopearlinterpolation$invokeCutoutTexture().orElse(null);
            this.ghostType = GhostRenderType.isGhostable(texture) ? RenderType.entityTranslucent(texture, false) : null;
        }
        return this.ghostType;
    }
}
