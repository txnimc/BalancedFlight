package com.vice.balancedflight.foundation.recipe;

import com.vice.balancedflight.foundation.compat.RingSlots;

//? if neoforge {
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;
//?} else {
/*import com.google.gson.JsonObject;
import com.vice.balancedflight.BalancedFlight;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
*///?}

/** Recipe condition: the ring can be worn and is not turned off, so there is a point in crafting it. */
public final class FlightRingEnabledCondition implements ICondition {
    public static final FlightRingEnabledCondition INSTANCE = new FlightRingEnabledCondition();

    //? if neoforge {
    public static final MapCodec<FlightRingEnabledCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
    //?} else {
    /*public static final ResourceLocation ID = BalancedFlight.id("flight_ring_enabled");

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    public static final class Serializer implements IConditionSerializer<FlightRingEnabledCondition> {
        @Override
        public void write(JsonObject json, FlightRingEnabledCondition value) {
        }

        @Override
        public FlightRingEnabledCondition read(JsonObject json) {
            return INSTANCE;
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    }
    *///?}

    private FlightRingEnabledCondition() {
    }

    @Override
    public boolean test(IContext context) {
        return RingSlots.ringEnabled();
    }
}
