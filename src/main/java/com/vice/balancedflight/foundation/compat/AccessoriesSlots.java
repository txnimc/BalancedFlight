package com.vice.balancedflight.foundation.compat;

import io.wispforest.accessories.api.AccessoriesCapability;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/** Accessories: the ring fits in ring and charm slots, which its item tags are enough for. */
final class AccessoriesSlots implements SlotMod {
    @Override
    public boolean isWearing(Player player, Item item) {
        AccessoriesCapability worn = AccessoriesCapability.get(player);
        return worn != null && worn.isEquipped(item);
    }
}
