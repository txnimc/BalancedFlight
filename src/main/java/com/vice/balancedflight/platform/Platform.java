package com.vice.balancedflight.platform;

import com.vice.balancedflight.foundation.network.FlightState;
import net.minecraft.server.level.ServerPlayer;

/**
 * What the mod needs from the mod loader: the seam between the shared code and platform/neoforge and platform/forge.
 * Each loader's entry class implements it and passes itself to BalancedFlight.init.
 */
public interface Platform {
    /** "neoforge" or "forge". */
    String loader();

    boolean isClient();

    boolean isModLoaded(String modId);

    /** Tells a player's game what this server lets them do. */
    void sendState(ServerPlayer player, FlightState state);

    /** Client: asks the server for a free firework boost. */
    void requestRocket();

    static Platform get() {
        return Holder.current;
    }

    static void set(Platform platform) {
        Holder.current = platform;
    }

    final class Holder {
        private static volatile Platform current;

        private Holder() {
        }
    }
}
