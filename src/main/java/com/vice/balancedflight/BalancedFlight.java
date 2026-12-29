package com.vice.balancedflight;

import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import com.vice.balancedflight.foundation.compat.RingSlots;
import com.vice.balancedflight.foundation.network.FlightState;
import com.vice.balancedflight.platform.Platform;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common entry point. Every loader's entry class (platform/<loader>) calls {@link #init} first, on both sides. */
public final class BalancedFlight {
    public static final String MODID = "balancedflight";
    public static final String NAME = "Create: Balanced Flight";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    private BalancedFlight() {
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        LOGGER.info("{} loaded on {}", NAME, platform.loader());
    }

    /** Once everything is registered, on the main thread. */
    public static void commonSetup() {
        // Create asks this for the stress network as well as for tooltips
        BlockStressValues.IMPACTS.register(AllContent.FLIGHT_ANCHOR.get(), () -> FlightState.shown().anchorStress());
        TooltipModifier.REGISTRY.register(AllContent.FLIGHT_ANCHOR_ITEM.get(),
            TooltipModifier.mapNull(KineticStats.create(AllContent.FLIGHT_ANCHOR_ITEM.get())));
        RingSlots.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
