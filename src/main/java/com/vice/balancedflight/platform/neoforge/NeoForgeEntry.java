package com.vice.balancedflight.platform.neoforge;

//? neoforge {
import com.vice.balancedflight.AllContent;
import com.vice.balancedflight.BalancedFlight;
import com.vice.balancedflight.content.flightAnchor.ActiveAnchors;
import com.vice.balancedflight.content.flightAnchor.FlightController;
import com.vice.balancedflight.foundation.config.BalancedFlightConfig;
import com.vice.balancedflight.foundation.network.FlightState;
import com.vice.balancedflight.platform.Platform;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(BalancedFlight.MODID)
public final class NeoForgeEntry implements Platform {
    private final Dist dist;

    public NeoForgeEntry(IEventBus modBus, ModContainer container, Dist dist) {
        this.dist = dist;
        BalancedFlight.init(this);
        AllContent.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, BalancedFlightConfig.SPEC, BalancedFlightConfig.FILE);
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(BalancedFlight::commonSetup));
        modBus.addListener(RegisterPayloadHandlersEvent.class, NeoForgeEntry::registerPackets);

        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player)
                FlightController.tick(player);
        });
        NeoForge.EVENT_BUS.addListener(LivingFallEvent.class, event -> {
            if (FlightController.ignoresFallDamage(event.getEntity()))
                event.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener(LivingIncomingDamageEvent.class, event -> {
            if (event.getSource().is(DamageTypes.FLY_INTO_WALL) && FlightController.ignoresWallDamage(event.getEntity()))
                event.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> ActiveAnchors.clear());
    }

    private static void registerPackets(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(StatePacket.TYPE, StatePacket.CODEC, (packet, context) -> FlightState.receive(packet.state()));
        registrar.playToServer(RocketPacket.TYPE, RocketPacket.CODEC, (packet, context) -> {
            if (context.player() instanceof ServerPlayer player)
                FlightController.fireRocket(player);
        });
    }

    private record StatePacket(FlightState state) implements CustomPacketPayload {
        static final Type<StatePacket> TYPE = new Type<>(BalancedFlight.id("state"));
        static final StreamCodec<RegistryFriendlyByteBuf, StatePacket> CODEC =
            StreamCodec.of((buffer, packet) -> packet.state.write(buffer), buffer -> new StatePacket(FlightState.read(buffer)));

        @Override
        public Type<StatePacket> type() {
            return TYPE;
        }
    }

    private record RocketPacket() implements CustomPacketPayload {
        static final Type<RocketPacket> TYPE = new Type<>(BalancedFlight.id("rocket"));
        static final StreamCodec<RegistryFriendlyByteBuf, RocketPacket> CODEC = StreamCodec.unit(new RocketPacket());

        @Override
        public Type<RocketPacket> type() {
            return TYPE;
        }
    }

    @Override
    public String loader() {
        return "neoforge";
    }

    @Override
    public boolean isClient() {
        return dist.isClient();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public void sendState(ServerPlayer player, FlightState state) {
        PacketDistributor.sendToPlayer(player, new StatePacket(state));
    }

    @Override
    public void requestRocket() {
        PacketDistributor.sendToServer(new RocketPacket());
    }
}
//?}
