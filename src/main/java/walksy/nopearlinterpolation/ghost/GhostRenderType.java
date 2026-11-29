package walksy.nopearlinterpolation.ghost;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public interface GhostRenderType {

    RenderType getGhostType();

    static RenderType of(final RenderType type) {
        return type instanceof GhostRenderType ghost ? ghost.getGhostType() : null;
    }

    static boolean isGhostable(final Identifier texture) {
        return texture != null && !texture.getPath().contains("glint");
    }
}
