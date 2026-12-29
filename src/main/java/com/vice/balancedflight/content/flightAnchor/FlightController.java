package com.vice.balancedflight.content.flightAnchor;

import com.google.common.collect.MapMaker;
import com.vice.balancedflight.foundation.compat.RingSlots;
import com.vice.balancedflight.foundation.config.BalancedFlightConfig;
import com.vice.balancedflight.foundation.network.FlightState;
import com.vice.balancedflight.platform.Platform;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Map;

//? if >=1.21 {
import com.vice.balancedflight.BalancedFlight;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.neoforge.common.NeoForgeMod;
//?}

/** Decides who may fly, on the server. The client is told what it has to know (FlightState). */
public final class FlightController {
    private static final int ROCKET_COOLDOWN = 20;
    private static final int SLOW_FALLING_TICKS = 200;

    /** What is known about a player. Weak keys compare by identity, so a respawned player starts over. */
    private static final Map<ServerPlayer, PlayerFlight> PLAYERS = new MapMaker().weakKeys().makeMap();

    private static final class PlayerFlight {
        boolean ring;
        boolean nearAnchor;
        boolean creative;
        boolean elytra;
        /** 1.20.1: this mod allowed the player to fly, so it is also the one to take that back. */
        boolean granted;
        int nextRocket;
        FlightState sent;
    }

    private FlightController() {
    }

    /** Server, once per tick for each player. */
    public static void tick(ServerPlayer player) {
        PlayerFlight flight = PLAYERS.computeIfAbsent(player, p -> new PlayerFlight());

        flight.ring = RingSlots.ringEnabled() && RingSlots.isWearingRing(player);
        flight.nearAnchor = ActiveAnchors.isInRange(player);
        flight.creative = flight.ring && BalancedFlightConfig.RING_CREATIVE.get()
            || flight.nearAnchor && BalancedFlightConfig.ANCHOR_CREATIVE.get();
        flight.elytra = flight.ring && BalancedFlightConfig.RING_ELYTRA.get()
            || flight.nearAnchor && BalancedFlightConfig.ANCHOR_ELYTRA.get();

        applyCreativeFlight(player, flight);

        if (flight.sent == null || flight.sent.elytra() != flight.elytra || player.tickCount % 20 == 0) {
            FlightState state = FlightState.current(flight.elytra);
            if (!state.equals(flight.sent)) {
                flight.sent = state;
                Platform.get().sendState(player, state);
            }
        }
    }

    // Flight from other mods is never touched: this only takes back what it gave.
    //? if >=1.21 {
    private static final ResourceLocation MODIFIER = BalancedFlight.id("flight");

    private static void applyCreativeFlight(ServerPlayer player, PlayerFlight flight) {
        AttributeInstance attribute = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (attribute == null || attribute.hasModifier(MODIFIER) == flight.creative)
            return;

        if (flight.creative) {
            attribute.addTransientModifier(new AttributeModifier(MODIFIER, 1, AttributeModifier.Operation.ADD_VALUE));
            return;
        }

        attribute.removeModifier(MODIFIER);
        if (!player.mayFly())
            dropOutOfFlight(player);
    }
    //?} else {
    /*private static void applyCreativeFlight(ServerPlayer player, PlayerFlight flight) {
        if (player.isCreative() || player.isSpectator()) {
            flight.granted = false;
            return;
        }

        if (flight.creative && !player.getAbilities().mayfly) {
            flight.granted = true;
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
        } else if (!flight.creative && flight.granted) {
            flight.granted = false;
            player.getAbilities().mayfly = false;
            dropOutOfFlight(player);
        }
    }
    *///?}

    private static void dropOutOfFlight(ServerPlayer player) {
        boolean wasFlying = player.getAbilities().flying;
        player.getAbilities().flying = false;
        player.onUpdateAbilities();

        // A soft landing for someone who was in the air. Whoever only walked out of range doesn't need it.
        if (wasFlying && player.isAlive() && !player.onGround() && !player.hasEffect(MobEffects.SLOW_FALLING))
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, SLOW_FALLING_TICKS));
    }

    /** Both sides: whether someone can glide without an elytra now. For other players on a client this is always false. */
    public static boolean canGlide(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            PlayerFlight flight = PLAYERS.get(player);
            return flight != null && flight.elytra;
        }
        return entity instanceof Player player && player.isLocalPlayer() && FlightState.shown().elytra();
    }

    public static boolean ignoresFallDamage(LivingEntity entity) {
        PlayerFlight flight = entity instanceof ServerPlayer player ? PLAYERS.get(player) : null;
        return flight != null && (flight.ring && BalancedFlightConfig.NO_FALL_DAMAGE_WITH_RING.get()
            || flight.nearAnchor && BalancedFlightConfig.NO_FALL_DAMAGE_NEAR_ANCHOR.get());
    }

    public static boolean ignoresWallDamage(LivingEntity entity) {
        return entity instanceof ServerPlayer && canGlide(entity) && BalancedFlightConfig.NO_ELYTRA_DAMAGE.get();
    }

    /** Server: a player asks for a free firework boost. Everything is checked here, whatever the client thinks. */
    public static void fireRocket(ServerPlayer player) {
        PlayerFlight flight = PLAYERS.get(player);
        if (flight == null || !flight.elytra || !player.isFallFlying() || player.isSpectator()
            || !BalancedFlightConfig.FREE_ROCKETS.get() || player.tickCount < flight.nextRocket)
            return;

        flight.nextRocket = player.tickCount + ROCKET_COOLDOWN;
        player.level().addFreshEntity(new FireworkRocketEntity(player.level(), new ItemStack(Items.FIREWORK_ROCKET), player));
    }
}
