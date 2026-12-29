package com.vice.balancedflight.foundation.config;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * config/balanced_flight.toml. Only the server's file counts in multiplayer: players are told what they need of it
 * (FlightState). The long option names are those of the older versions, so that existing files keep working.
 */
public final class BalancedFlightConfig {
    public static final String FILE = "balanced_flight.toml";
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ENABLE_RING;
    public static final ModConfigSpec.BooleanValue RING_CREATIVE;
    public static final ModConfigSpec.BooleanValue RING_ELYTRA;
    public static final ModConfigSpec.BooleanValue ANCHOR_CREATIVE;
    public static final ModConfigSpec.BooleanValue ANCHOR_ELYTRA;

    public static final ModConfigSpec.DoubleValue ANCHOR_DISTANCE;
    public static final ModConfigSpec.DoubleValue ANCHOR_STRESS;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> ANCHOR_DIMENSIONS;
    public static final ModConfigSpec.BooleanValue NO_FALL_DAMAGE_WITH_RING;
    public static final ModConfigSpec.BooleanValue NO_FALL_DAMAGE_NEAR_ANCHOR;

    public static final ModConfigSpec.BooleanValue NO_ELYTRA_DAMAGE;
    public static final ModConfigSpec.BooleanValue TAKE_OFF;
    public static final ModConfigSpec.BooleanValue FREE_ROCKETS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Balanced Flight Settings", "In multiplayer the server's settings are used.").push("Settings");

        b.push("Flight Options");
        ENABLE_RING = b.comment("Turn this off to disable the Ascended Flight Ring: it can't be crafted and does nothing when worn.",
                "The ring also needs Curios or Accessories, and is disabled when neither is installed.",
                "The recipe follows after a restart or /reload.")
            .define("Enable Ascended Flight Ring", true);
        RING_CREATIVE = b.define("Ascended Ring Gives Unlimited Creative Flight (will fall back to Basic tier inside range)", true);
        RING_ELYTRA = b.define("Ascended Ring Also Works As Elytra", true);
        ANCHOR_CREATIVE = b.define("Flight Anchor Gives Creative Flight", true);
        ANCHOR_ELYTRA = b.define("Flight Anchor Gives Elytra Flight", false);
        b.pop();

        b.push("Balancing Config");
        ANCHOR_STRESS = b.comment("Stress the Flight Anchor uses, in SU for each RPM. It turns at 30 RPM or more, so the default of 256 is 7680 SU at least.")
            .defineInRange("Flight Anchor Stress Impact (SU per RPM)", 256.0D, 0.0D, 1048576.0D);
        ANCHOR_DISTANCE = b.defineInRange("Anchor Distance Multiplier (0d -> 10d, default 1d)", 1.0D, 0.0D, 10.0D);
        ANCHOR_DIMENSIONS = b.comment("Dimensions the Flight Anchor works in. \"*\" is every dimension.")
            .defineList("Flight Anchor Dimensions", List.of("minecraft:overworld"),
                entry -> entry instanceof String name && (name.equals("*") || ResourceLocation.tryParse(name) != null));
        NO_FALL_DAMAGE_WITH_RING = b.define("Disable Fall Damage When Wearing Ascended Ring", true);
        NO_FALL_DAMAGE_NEAR_ANCHOR = b.define("Disable Fall Damage Near Flight Anchor", true);
        b.pop();

        b.push("Enhanced Elytra Mechanics");
        NO_ELYTRA_DAMAGE = b.comment("These are about the elytra flight of the ring and the anchor. Other elytras are not changed.")
            .define("Disable Elytra Damage", true);
        TAKE_OFF = b.define("Enable Take Off Mechanic", true);
        FREE_ROCKETS = b.define("Infinite Rockets", true);
        b.pop();

        b.pop();
        SPEC = b.build();
    }

    private BalancedFlightConfig() {
    }

    public static List<String> anchorDimensions() {
        return List.copyOf(ANCHOR_DIMENSIONS.get());
    }

    public static boolean anchorWorksIn(ResourceKey<Level> dimension) {
        List<? extends String> allowed = ANCHOR_DIMENSIONS.get();
        return allowed.contains("*") || allowed.contains(dimension.location().toString());
    }
}
