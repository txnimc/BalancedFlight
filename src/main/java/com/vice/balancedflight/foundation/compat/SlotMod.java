package com.vice.balancedflight.foundation.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/** A mod that adds slots to wear the ring in. Each one has its own class, only loaded when that mod is installed. */
interface SlotMod {
    boolean isWearing(Player player, Item item);

    /** Tells the mod about the ring, once items are registered. */
    default void register(Item ring) {
    }
}
