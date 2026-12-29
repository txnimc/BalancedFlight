package com.vice.balancedflight.content.flightAnchor;

import com.vice.balancedflight.foundation.compat.SableShips;
import com.vice.balancedflight.foundation.config.BalancedFlightConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** The powered flight anchors of the server, in all dimensions. Only used on the server thread. */
public final class ActiveAnchors {
    private static final Set<FlightAnchorEntity> ANCHORS = Collections.newSetFromMap(new IdentityHashMap<>());

    private ActiveAnchors() {
    }

    static void add(FlightAnchorEntity anchor) {
        ANCHORS.add(anchor);
    }

    static void remove(FlightAnchorEntity anchor) {
        ANCHORS.remove(anchor);
    }

    public static void clear() {
        ANCHORS.clear();
    }

    /** Whether the player is in range of a powered anchor. Height doesn't count, only the horizontal distance. */
    public static boolean isInRange(Player player) {
        if (ANCHORS.isEmpty() || !BalancedFlightConfig.anchorWorksIn(player.level().dimension()))
            return false;

        double multiplier = BalancedFlightConfig.ANCHOR_DISTANCE.get();
        for (FlightAnchorEntity anchor : ANCHORS) {
            if (anchor.getLevel() != player.level())
                continue;

            double range = Math.abs(anchor.getSpeed()) * multiplier;
            Vec3 center = SableShips.toWorld(anchor.getLevel(), Vec3.atCenterOf(anchor.getBlockPos()));
            double x = center.x - player.getX();
            double z = center.z - player.getZ();
            if (x * x + z * z < range * range)
                return true;
        }
        return false;
    }
}
