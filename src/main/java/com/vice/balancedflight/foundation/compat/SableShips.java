package com.vice.balancedflight.foundation.compat;

import com.vice.balancedflight.platform.Platform;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Sable, and Create Aeronautics on top of it: the blocks of a ship are stored far away from where the ship is seen, so
 * a block's position has to be converted before it is compared with a player's.
 */
public final class SableShips {
    private static final boolean LOADED = Platform.get().isModLoaded("sable");

    private SableShips() {
    }

    /** Where a position is in the world, also when it is part of a ship. */
    public static Vec3 toWorld(Level level, Vec3 position) {
        //? if neoforge {
        if (LOADED)
            return Sable.toWorld(level, position);
        //?}
        return position;
    }

    //? if neoforge {
    /** Only loaded when Sable is installed. */
    private static final class Sable {
        static Vec3 toWorld(Level level, Vec3 position) {
            return dev.ryanhcode.sable.companion.SableCompanion.INSTANCE.projectOutOfSubLevel(level, position);
        }
    }
    //?}
}
