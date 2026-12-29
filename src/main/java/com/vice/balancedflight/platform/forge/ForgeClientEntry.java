package com.vice.balancedflight.platform.forge;

//? forge {
/*import com.vice.balancedflight.AllContent;
import com.vice.balancedflight.BalancedFlightClient;
import com.vice.balancedflight.content.flightAnchor.render.FlightAnchorRenderer;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/^* Only loaded on the client. ^/
final class ForgeClientEntry {
    private ForgeClientEntry() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(BalancedFlightClient::setup));
        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(BalancedFlightClient.TAKE_OFF));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
            event.registerBlockEntityRenderer(AllContent.FLIGHT_ANCHOR_ENTITY.get(), context -> new FlightAnchorRenderer()));

        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END)
                BalancedFlightClient.tick();
        });
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> BalancedFlightClient.leaveServer());
    }
}
*///?}
