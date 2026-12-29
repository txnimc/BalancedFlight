package com.vice.balancedflight;

import com.mojang.blaze3d.platform.InputConstants;
import com.vice.balancedflight.content.flightAnchor.FlightAnchorPonder;
import com.vice.balancedflight.foundation.network.FlightState;
import com.vice.balancedflight.platform.Platform;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;

/** Client side: the take off key and free rockets. Each loader's entry class calls these. */
public final class BalancedFlightClient {
    public static final KeyMapping TAKE_OFF = new KeyMapping("key.take_off", KeyConflictContext.IN_GAME, KeyModifier.CONTROL,
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.category." + BalancedFlight.MODID);

    private static final double TAKE_OFF_SPEED = 2.35;
    /** Enough to get off the ground when looking straight ahead or down. */
    private static final double MIN_LIFT = 0.42;
    private static final int TAKE_OFF_TICKS = 10;
    private static final int ROCKET_INTERVAL = 40;

    private static int takingOff;
    private static int rocketWait;

    private BalancedFlightClient() {
    }

    public static void setup() {
        PonderIndex.addPlugin(new FlightAnchorPonder());
    }

    /** After each client tick, when the player's movement of that tick has been sent. */
    public static void tick() {
        LocalPlayer player = Minecraft.getInstance().player;
        boolean takeOffPressed = false;
        while (TAKE_OFF.consumeClick())
            takeOffPressed = true;
        if (player == null || !FlightState.shown().elytra()) {
            takingOff = 0;
            return;
        }

        if (takeOffPressed && player.onGround() && !player.isPassenger() && FlightState.shown().takeOff()) {
            Vec3 push = player.getLookAngle().scale(TAKE_OFF_SPEED);
            player.setDeltaMovement(push.x, Math.max(push.y, MIN_LIFT), push.z);
            takingOff = TAKE_OFF_TICKS;
        } else if (takingOff > 0) {
            // The server only lets players glide who are off the ground, so this waits until it knows
            takingOff--;
            if (player.tryToStartFallFlying()) {
                takingOff = 0;
                player.connection.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
            }
        }

        if (rocketWait > 0)
            rocketWait--;
        else if (player.isFallFlying() && FlightState.shown().freeRockets() && player.input.hasForwardImpulse()
            && (player.isSprinting() || Minecraft.getInstance().options.keySprint.isDown())) {
            rocketWait = ROCKET_INTERVAL;
            Platform.get().requestRocket();
        }
    }

    public static void leaveServer() {
        FlightState.receive(null);
        takingOff = 0;
    }
}
