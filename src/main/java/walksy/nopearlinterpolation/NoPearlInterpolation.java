package walksy.nopearlinterpolation;

import main.walksy.lib.api.event.WalksyLibEvents;
import net.fabricmc.api.ModInitializer;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import walksy.nopearlinterpolation.handler.FakeHandler;
import walksy.nopearlinterpolation.handler.PearlHandler;
import walksy.nopearlinterpolation.render.GhostRenderer;

public class NoPearlInterpolation implements ModInitializer {

    @Override
    public void onInitialize() {
        WalksyLibEvents.START_RECEIVE_PACKET_MAIN.register((packet, listener, cancellable) -> {
            if (packet instanceof final ClientboundRemoveEntitiesPacket remove) {
                PearlHandler.onEntitiesRemoved(remove);
            }
        });
        WalksyLibEvents.END_RECEIVE_PACKET_MAIN.register((packet, listener, cancellable) -> PearlHandler.update());
        WalksyLibEvents.START_CLIENT_TICK.register(client -> PearlHandler.tick());
        WalksyLibEvents.END_CLIENT_TICK.register(client -> FakeHandler.tick());
        WalksyLibEvents.RENDER_3D.register(GhostRenderer::render);
    }
}
