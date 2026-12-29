package com.vice.balancedflight.content.flightAnchor;

import com.vice.balancedflight.foundation.network.FlightState;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

public class FlightAnchorItem extends BlockItem implements GeoAnimatable {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public FlightAnchorItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    //? if >=1.21 {
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    //?} else
    /*public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag flag) {*/
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.balancedflight.flight_anchor").withStyle(ChatFormatting.WHITE));

        List<String> dimensions = FlightState.shown().anchorDimensions();
        if (!dimensions.contains("*")) {
            Component names = dimensions.stream().map(FlightAnchorItem::dimensionName)
                .reduce((a, b) -> Component.empty().append(a).append(", ").append(b)).orElse(Component.literal("-"));
            tooltip.add(Component.translatable("tooltip.balancedflight.flight_anchor.dimensions", names).withStyle(ChatFormatting.RED));
        }
    }

    private static Component dimensionName(String id) {
        return id.startsWith("minecraft:")
            ? Component.translatable("tooltip.balancedflight.dimension." + id.substring("minecraft:".length()))
            : Component.literal(id);
    }

    //? if <1.21 {
    /*@Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new com.vice.balancedflight.content.flightAnchor.render.FlightAnchorItemExtensions());
    }
    *///?}

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // The item doesn't move
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object item) {
        // It shares its model with the block: GeckoLib needs a running clock to put the parts back in place
        return Util.getMillis() / 50.0;
    }
}
