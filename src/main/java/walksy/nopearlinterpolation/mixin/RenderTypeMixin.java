package walksy.nopearlinterpolation.mixin;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import walksy.nopearlinterpolation.ghost.GhostRenderType;

@Mixin(RenderType.class)
public abstract class RenderTypeMixin implements GhostRenderType {

    @Shadow
    @Final
    private RenderSetup state;

    @Unique
    private RenderType ghostType;

    @Unique
    private boolean ghostTypeResolved;

    @Override
    public RenderType getGhostType() {
        if (!this.ghostTypeResolved) {
            this.ghostTypeResolved = true;
            final Object binding = ((RenderSetupAccessor) (Object) this.state).nopearlinterpolation$getTextures().get("Sampler0");
            final Identifier texture = binding != null ? ((TextureBindingAccessor) binding).nopearlinterpolation$getLocation() : null;
            this.ghostType = GhostRenderType.isGhostable(texture) ? RenderTypes.entityTranslucent(texture, false) : null;
        }
        return this.ghostType;
    }
}
