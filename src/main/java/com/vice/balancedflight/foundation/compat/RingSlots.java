package com.vice.balancedflight.foundation.compat;

import com.vice.balancedflight.AllContent;
import com.vice.balancedflight.foundation.config.BalancedFlightConfig;
import com.vice.balancedflight.platform.Platform;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/** Where the ring is worn: Curios, Accessories or both, whichever is installed. */
public final class RingSlots {
    private static final List<SlotMod> MODS = findMods();

    private RingSlots() {
    }

    private static List<SlotMod> findMods() {
        List<SlotMod> mods = new ArrayList<>();
        if (Platform.get().isModLoaded("curios"))
            mods.add(new CuriosSlots());
        if (Platform.get().isModLoaded("accessories"))
            mods.add(new AccessoriesSlots());
        return List.copyOf(mods);
    }

    public static void register() {
        MODS.forEach(mod -> mod.register(AllContent.ASCENDED_FLIGHT_RING.get()));
    }

    /** Whether there is a slot to wear the ring in at all. */
    public static boolean available() {
        return !MODS.isEmpty();
    }

    /** Whether the ring does anything, by this game's own config. */
    public static boolean ringEnabled() {
        return available() && BalancedFlightConfig.ENABLE_RING.get();
    }

    public static boolean isWearingRing(Player player) {
        for (SlotMod mod : MODS) {
            if (mod.isWearing(player, AllContent.ASCENDED_FLIGHT_RING.get()))
                return true;
        }
        return false;
    }
}
