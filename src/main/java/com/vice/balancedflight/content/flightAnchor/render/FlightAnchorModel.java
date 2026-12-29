package com.vice.balancedflight.content.flightAnchor.render;

import com.vice.balancedflight.BalancedFlight;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

/** The anchor's model, the same for the block and the item. */
public class FlightAnchorModel<T extends GeoAnimatable> extends GeoModel<T> {
    private static final ResourceLocation MODEL = BalancedFlight.id("geo/flight_anchor.geo.json");
    private static final ResourceLocation TEXTURE = BalancedFlight.id("textures/block/flight_anchor.png");
    private static final ResourceLocation ANIMATIONS = BalancedFlight.id("animations/flight_anchor.animation.json");

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return ANIMATIONS;
    }
}
