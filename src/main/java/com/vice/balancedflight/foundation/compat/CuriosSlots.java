package com.vice.balancedflight.foundation.compat;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Curios: the ring fits in its own slot (data/balancedflight/curios), and in ring and charm slots. */
final class CuriosSlots implements SlotMod {
    @Override
    public boolean isWearing(Player player, Item item) {
        return CuriosApi.getCuriosInventory(player).map(worn -> worn.findFirstCurio(item).isPresent()).orElse(false);
    }

    @Override
    public void register(Item ring) {
        CuriosApi.registerCurio(ring, new ICurioItem() {
            @Override
            public boolean canEquipFromUse(SlotContext slot, ItemStack stack) {
                return true;
            }

            @Override
            public ICurio.SoundInfo getEquipSound(SlotContext slot, ItemStack stack) {
                //? if >=1.21 {
                return new ICurio.SoundInfo(SoundEvents.ARMOR_EQUIP_ELYTRA.value(), 1.0F, 1.0F);
                //?} else
                /*return new ICurio.SoundInfo(SoundEvents.ARMOR_EQUIP_ELYTRA, 1.0F, 1.0F);*/
            }
        });
    }
}
