package com.vice.balancedflight.content.angelRing;

import com.vice.balancedflight.foundation.compat.RingSlots;
import com.vice.balancedflight.foundation.network.FlightState;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class FlightRing extends Item {
    public FlightRing(Properties properties) {
        super(properties);
    }

    @Override
    //? if >=1.21 {
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    //?} else
    /*public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag flag) {*/
        tooltip.add(Component.translatable("tooltip.balancedflight.ascended_flight_ring").withStyle(ChatFormatting.GOLD));
        if (!RingSlots.available())
            tooltip.add(Component.translatable("tooltip.balancedflight.ascended_flight_ring.no_slot").withStyle(ChatFormatting.RED));
        else if (!FlightState.shown().ringEnabled())
            tooltip.add(Component.translatable("tooltip.balancedflight.ascended_flight_ring.disabled").withStyle(ChatFormatting.RED));
    }
}
