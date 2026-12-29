package com.vice.balancedflight.platform.neoforge;

//? neoforge {
import com.vice.balancedflight.AllContent;
import com.vice.balancedflight.BalancedFlight;
import com.vice.balancedflight.BalancedFlightClient;
import com.vice.balancedflight.content.flightAnchor.render.FlightAnchorItemExtensions;
import com.vice.balancedflight.content.flightAnchor.render.FlightAnchorRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

// A second @Mod class for the client only: a dedicated server never loads it.
@Mod(value = BalancedFlight.MODID, dist = Dist.CLIENT)
public final class NeoForgeClientEntry {
    public NeoForgeClientEntry(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(BalancedFlightClient::setup));
        modBus.addListener(RegisterKeyMappingsEvent.class, event -> event.register(BalancedFlightClient.TAKE_OFF));
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(AllContent.FLIGHT_ANCHOR_ENTITY.get(), context -> new FlightAnchorRenderer()));
        modBus.addListener(RegisterClientExtensionsEvent.class, event ->
            event.registerItem(new FlightAnchorItemExtensions(), AllContent.FLIGHT_ANCHOR_ITEM.get()));

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> BalancedFlightClient.tick());
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> BalancedFlightClient.leaveServer());
    }
}
//?}
