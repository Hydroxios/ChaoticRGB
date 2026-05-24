package fr.hydroxios.chaoticrgb.network;

import fr.hydroxios.chaoticrgb.ChaoticRGB;
import fr.hydroxios.chaoticrgb.integration.DraconicBridge;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = ChaoticRGB.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class NetworkHandler {
    private NetworkHandler() {
    }

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("2");
        registrar.playToServer(ChaoticColorPayload.TYPE, ChaoticColorPayload.STREAM_CODEC, NetworkHandler::handleColorUpdate);
    }

    private static void handleColorUpdate(final ChaoticColorPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            boolean applied = DraconicBridge.applyColorToOpenMenu(player, payload.rgb(), payload.clear(), payload.yoloMode());
            if (!applied) {
                ChaoticRGB.LOGGER.debug("Ignored ChaoticRGB color packet because active menu/stack was invalid");
            }
        });
    }
}
