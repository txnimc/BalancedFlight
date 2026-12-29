package com.vice.balancedflight.foundation.network;

import com.vice.balancedflight.foundation.compat.RingSlots;
import com.vice.balancedflight.foundation.config.BalancedFlightConfig;
import net.minecraft.network.FriendlyByteBuf;

import java.util.List;

/**
 * What the server tells a player: what they may do right now, and the settings their tooltips show. The server decides
 * all of it, a player's own config file changes nothing on someone else's server.
 */
public record FlightState(boolean elytra, boolean takeOff, boolean freeRockets, boolean ringEnabled,
                          double anchorStress, List<String> anchorDimensions) {
    private static volatile FlightState received;

    /** This server's settings, for a player who may or may not fly like with an elytra. */
    public static FlightState current(boolean elytra) {
        return new FlightState(elytra, BalancedFlightConfig.TAKE_OFF.get(), BalancedFlightConfig.FREE_ROCKETS.get(),
            RingSlots.ringEnabled(), BalancedFlightConfig.ANCHOR_STRESS.get(), BalancedFlightConfig.anchorDimensions());
    }

    /** Client: the state of the server this player is on, or this game's own settings outside of a world. */
    public static FlightState shown() {
        FlightState state = received;
        return state != null ? state : current(false);
    }

    /** Client: a new state from the server, or null when leaving it. */
    public static void receive(FlightState state) {
        received = state;
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(elytra);
        buffer.writeBoolean(takeOff);
        buffer.writeBoolean(freeRockets);
        buffer.writeBoolean(ringEnabled);
        buffer.writeDouble(anchorStress);
        buffer.writeCollection(anchorDimensions, FriendlyByteBuf::writeUtf);
    }

    public static FlightState read(FriendlyByteBuf buffer) {
        return new FlightState(buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean(),
            buffer.readDouble(), buffer.readList(FriendlyByteBuf::readUtf));
    }
}
