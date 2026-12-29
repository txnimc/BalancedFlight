package com.vice.balancedflight.platform.forge;

//? forge {
/*import com.vice.balancedflight.AllContent;
import com.vice.balancedflight.BalancedFlight;
import com.vice.balancedflight.content.flightAnchor.ActiveAnchors;
import com.vice.balancedflight.content.flightAnchor.FlightController;
import com.vice.balancedflight.foundation.config.BalancedFlightConfig;
import com.vice.balancedflight.foundation.network.FlightState;
import com.vice.balancedflight.foundation.recipe.FlightRingEnabledCondition;
import com.vice.balancedflight.platform.Platform;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod(BalancedFlight.MODID)
public final class ForgeEntry implements Platform {
    private static final String PROTOCOL = "3";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(BalancedFlight.id("main"),
        () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private record Rocket() {
    }

    public ForgeEntry(FMLJavaModLoadingContext context) {
        BalancedFlight.init(this);
        IEventBus modBus = context.getModEventBus();
        AllContent.register(modBus);
        CraftingHelper.register(new FlightRingEnabledCondition.Serializer());
        context.registerConfig(ModConfig.Type.COMMON, BalancedFlightConfig.SPEC, BalancedFlightConfig.FILE);
        registerPackets();
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(BalancedFlight::commonSetup));

        MinecraftForge.EVENT_BUS.addListener((TickEvent.PlayerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player)
                FlightController.tick(player);
        });
        MinecraftForge.EVENT_BUS.addListener((LivingFallEvent event) -> {
            if (FlightController.ignoresFallDamage(event.getEntity()))
                event.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((LivingAttackEvent event) -> {
            if (event.getSource().is(DamageTypes.FLY_INTO_WALL) && FlightController.ignoresWallDamage(event.getEntity()))
                event.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> ActiveAnchors.clear());

        if (isClient())
            ForgeClientEntry.init(modBus);
    }

    private static void registerPackets() {
        CHANNEL.messageBuilder(FlightState.class, 0, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(FlightState::write)
            .decoder(FlightState::read)
            .consumerMainThread((state, context) -> FlightState.receive(state))
            .add();
        CHANNEL.messageBuilder(Rocket.class, 1, NetworkDirection.PLAY_TO_SERVER)
            .encoder((rocket, buffer) -> { })
            .decoder(buffer -> new Rocket())
            .consumerMainThread((rocket, context) -> {
                ServerPlayer player = context.get().getSender();
                if (player != null)
                    FlightController.fireRocket(player);
            })
            .add();
    }

    @Override
    public String loader() {
        return "forge";
    }

    @Override
    public boolean isClient() {
        return FMLEnvironment.dist == Dist.CLIENT;
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public void sendState(ServerPlayer player, FlightState state) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), state);
    }

    @Override
    public void requestRocket() {
        CHANNEL.sendToServer(new Rocket());
    }
}
*///?}
