package com.vice.balancedflight.playtest;

import com.vice.balancedflight.AllContent;
import com.vice.balancedflight.content.flightAnchor.FlightAnchorEntity;
import com.vice.balancedflight.foundation.compat.RingSlots;
import com.vice.balancedflight.foundation.config.BalancedFlightConfig;
import com.vice.balancedflight.foundation.network.FlightState;
import com.vice.balancedflight.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ol1v3.comparator.api.CheckSet;
import ol1v3.comparator.api.Checks.Result;

import java.util.List;
import java.util.function.Function;

import static ol1v3.comparator.api.Checks.equal;
import static ol1v3.comparator.api.Checks.fail;
import static ol1v3.comparator.api.Checks.pass;
import static ol1v3.comparator.api.Checks.result;

/** This mod's playtest checks, run from a script with `java <name> [argument]` (dev/playtest/README.md). */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        // equip ring | equip none: what the player wears, in Curios or Accessories
        withServer("equip", (player, arg) -> {
            ItemStack stack = arg.equals("ring") ? new ItemStack(AllContent.ASCENDED_FLIGHT_RING.get()) : ItemStack.EMPTY;
            if (Platform.get().isModLoaded("curios"))
                Curios.wear(player, stack);
            else if (Platform.get().isModLoaded("accessories"))
                Accessories.wear(player, stack);
            else
                return fail("no slots");
            return pass(arg);
        });
        withServer("wearing", (player, arg) -> equal("wearing the ring", yes(arg), RingSlots.isWearingRing(player)));
        // may_fly yes|no: both sides agree on creative flight
        withServer("may_fly", (player, arg) -> {
            boolean server = mayFly(player), client = mayFly(Minecraft.getInstance().player);
            return result(server == yes(arg) && client == yes(arg), "server " + server + ", client " + client);
        });
        withServer("flying", (player, arg) -> equal("creative flying", yes(arg), player.getAbilities().flying));
        withServer("gliding", (player, arg) -> {
            boolean client = Minecraft.getInstance().player.isFallFlying();
            return result(player.isFallFlying() == yes(arg) && client == yes(arg), "server " + player.isFallFlying() + ", client " + client);
        });
        withServer("start_flying", (player, arg) -> {
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            return pass("flying");
        });
        // Another mod's flight, which this one must leave alone
        withServer("other_mod_flight", (player, arg) -> {
            //? if >=1.21 {
            var attribute = player.getAttribute(net.neoforged.neoforge.common.NeoForgeMod.CREATIVE_FLIGHT);
            var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("othermod", "flight");
            attribute.removeModifier(id);
            if (yes(arg))
                attribute.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, 1,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
            //?} else {
            /*player.getAbilities().mayfly = yes(arg);
            player.onUpdateAbilities();
            *///?}
            return pass("other flight " + arg);
        });
        withServer("health", (player, arg) -> equal("health", Float.parseFloat(arg), player.getHealth()));
        // speed <at least>: how fast the player moves, blocks per tick
        withServer("speed", (player, arg) -> {
            double speed = Minecraft.getInstance().player.getDeltaMovement().length();
            return result(speed >= Double.parseDouble(arg), "speed " + speed);
        });
        // anchor <x> <y> <z> on|off, and the beam on the client
        withServer("anchor", (player, arg) -> {
            String[] args = arg.split(" ");
            BlockPos pos = new BlockPos(Integer.parseInt(args[0]), Integer.parseInt(args[1]), Integer.parseInt(args[2]));
            if (!(player.level().getBlockEntity(pos) instanceof FlightAnchorEntity server)
                || !(Minecraft.getInstance().level.getBlockEntity(pos) instanceof FlightAnchorEntity client))
                return fail("no anchor");
            int beam = client.beam().sections().size();
            return result(server.isActive() == yes(args[3]) && client.isActive() == yes(args[3]) && (beam > 0) == yes(args[3]),
                "server " + server.isActive() + ", client " + client.isActive() + ", beam " + client.beam().sections());
        });
        // stress <x> <y> <z> <SU>: what the anchor takes from its network
        withServer("stress", (player, arg) -> {
            String[] args = arg.split(" ");
            BlockPos pos = new BlockPos(Integer.parseInt(args[0]), Integer.parseInt(args[1]), Integer.parseInt(args[2]));
            if (!(player.level().getBlockEntity(pos) instanceof FlightAnchorEntity anchor) || !anchor.hasNetwork())
                return fail("no anchor with a network");
            return equal("stress", Float.parseFloat(args[3]), anchor.getOrCreateNetwork().calculateStress());
        });
        // config <name> <value>
        withServer("config", (player, arg) -> {
            String[] args = arg.split(" ");
            switch (args[0]) {
                case "ring" -> BalancedFlightConfig.ENABLE_RING.set(yes(args[1]));
                case "ring_creative" -> BalancedFlightConfig.RING_CREATIVE.set(yes(args[1]));
                case "ring_elytra" -> BalancedFlightConfig.RING_ELYTRA.set(yes(args[1]));
                case "take_off" -> BalancedFlightConfig.TAKE_OFF.set(yes(args[1]));
                case "free_rockets" -> BalancedFlightConfig.FREE_ROCKETS.set(yes(args[1]));
                case "no_elytra_damage" -> BalancedFlightConfig.NO_ELYTRA_DAMAGE.set(yes(args[1]));
                case "anchor_elytra" -> BalancedFlightConfig.ANCHOR_ELYTRA.set(yes(args[1]));
                case "stress" -> BalancedFlightConfig.ANCHOR_STRESS.set(Double.parseDouble(args[1]));
                default -> {
                    return fail("no setting " + args[0]);
                }
            }
            return pass(arg);
        });
        // client <ring on yes|no> <stress>: what the server told this game
        withServer("told", (player, arg) -> {
            String[] args = arg.split(" ");
            FlightState state = FlightState.shown();
            return result(state.ringEnabled() == yes(args[0]) && state.anchorStress() == Double.parseDouble(args[1]), state.toString());
        });
        // defaults: a new config file has only the anchor's own flight on
        withServer("defaults", (player, arg) -> {
            boolean off = !BalancedFlightConfig.ENABLE_RING.get() && !BalancedFlightConfig.RING_ELYTRA.get()
                && !BalancedFlightConfig.ANCHOR_ELYTRA.get() && !BalancedFlightConfig.TAKE_OFF.get()
                && !BalancedFlightConfig.FREE_ROCKETS.get() && !BalancedFlightConfig.NO_ELYTRA_DAMAGE.get();
            return result(off && BalancedFlightConfig.ANCHOR_CREATIVE.get(), "ring and elytra settings off: " + off);
        });
        // ring_slot yes|no: whether players have the Curios slot for the ring
        withServer("ring_slot", (player, arg) -> equal("ring slot", yes(arg), CuriosSlot.exists(player)));
        withServer("ring_recipe", (player, arg) -> {
            var id = net.minecraft.resources.ResourceLocation.tryParse("create:mechanical_crafting/ascended_flight_ring");
            boolean there = player.server.getRecipeManager().byKey(id).isPresent();
            return equal("ring recipe", yes(arg), there);
        });
        withServer("anchor_recipe", (player, arg) -> {
            var id = net.minecraft.resources.ResourceLocation.tryParse("balancedflight:sequenced_assembly/flight_anchor");
            return equal("anchor recipe", yes(arg), player.server.getRecipeManager().byKey(id).isPresent());
        });
        withServer("rockets", (player, arg) -> {
            var rockets = player.level().getEntitiesOfClass(net.minecraft.world.entity.projectile.FireworkRocketEntity.class,
                player.getBoundingBox().inflate(64));
            return result(!rockets.isEmpty() == yes(arg), rockets.size() + " rockets");
        });
        // tooltip anchor|ring: written to the log and into the detail
        withServer("tooltip", (player, arg) -> {
            ItemStack stack = new ItemStack(arg.equals("ring") ? AllContent.ASCENDED_FLIGHT_RING.get() : AllContent.FLIGHT_ANCHOR_ITEM.get());
            //? if >=1.21 {
            List<net.minecraft.network.chat.Component> lines = stack.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.EMPTY,
                Minecraft.getInstance().player, net.minecraft.world.item.TooltipFlag.NORMAL);
            //?} else
            /*List<net.minecraft.network.chat.Component> lines = stack.getTooltipLines(Minecraft.getInstance().player, net.minecraft.world.item.TooltipFlag.NORMAL);*/
            return pass(lines.stream().map(net.minecraft.network.chat.Component::getString).toList().toString());
        });
        // ponder: opens the anchor's scene
        // ship_beam: some anchor the client knows, wherever its blocks are stored, is running and has a beam
        ol1v3.comparator.api.Checks.register("ship_beam", () -> {
            //? if neoforge
            return Ships.beam();
            //? if !neoforge
            /*return fail("no ships on this version");*/
        });
        // The script can't hold Ctrl: puts the take off key on C alone
        ol1v3.comparator.api.Checks.register("simple_take_off_key", () -> {
            var key = com.vice.balancedflight.BalancedFlightClient.TAKE_OFF;
            key.setKeyModifierAndCode(net.neoforged.neoforge.client.settings.KeyModifier.NONE, key.getDefaultKey());
            net.minecraft.client.KeyMapping.resetMapping();
            return pass("set");
        });
        ol1v3.comparator.api.Checks.register("ponder", () -> {
            Minecraft.getInstance().setScreen(net.createmod.ponder.foundation.ui.PonderUI.of(new ItemStack(AllContent.FLIGHT_ANCHOR_ITEM.get())));
            return pass("open");
        });
    }

    private static boolean yes(String arg) {
        return arg.equals("yes") || arg.equals("on");
    }

    private static boolean mayFly(Player player) {
        //? if >=1.21 {
        return player.mayFly();
        //?} else
        /*return player.getAbilities().mayfly;*/
    }

    private interface ServerCheck {
        Result run(ServerPlayer player, String argument);
    }

    private static void withServer(String name, ServerCheck check) {
        Function<String, Result> run = arg -> {
            var server = Minecraft.getInstance().getSingleplayerServer();
            // On the server's thread: elsewhere the world hides its block entities
            return server.submit(() -> check.run(server.getPlayerList().getPlayer(Minecraft.getInstance().player.getUUID()),
                arg == null ? "" : arg.trim())).join();
        };
        ol1v3.comparator.api.Checks.registerWithArgument(name, run);
    }

    private static final class Curios {
        static void wear(ServerPlayer player, ItemStack stack) {
            top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player)
                .ifPresent(worn -> worn.setEquippedCurio("flight_ring", 0, stack));
        }
    }

    private static final class Accessories {
        static void wear(ServerPlayer player, ItemStack stack) {
            var worn = io.wispforest.accessories.api.AccessoriesCapability.get(player);
            if (stack.isEmpty())
                worn.getContainers().get("ring").getAccessories().setItem(0, ItemStack.EMPTY);
            else
                worn.attemptToEquipAccessory(stack);
        }
    }

    //? if neoforge {
    private static final class Ships {
        static Result beam() {
            var client = Minecraft.getInstance();
            for (var ship : dev.ryanhcode.sable.companion.SableCompanion.INSTANCE.getAllIntersecting(client.level,
                new dev.ryanhcode.sable.companion.math.BoundingBox3d(client.player.getBoundingBox().inflate(64)))) {
                BlockPos center = BlockPos.containing(ship.logicalPose().rotationPoint().x(), ship.logicalPose().rotationPoint().y(), ship.logicalPose().rotationPoint().z());
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -8, -8), center.offset(8, 8, 8))) {
                    if (client.level.getBlockEntity(pos) instanceof FlightAnchorEntity anchor)
                        return result(anchor.isActive() && !anchor.beam().sections().isEmpty(),
                            pos + ", active " + anchor.isActive() + ", beam " + anchor.beam().sections());
                }
            }
            return fail("no ship with an anchor");
        }
    }
    //?}

    /** Only loaded when Curios is installed. */
    private static final class CuriosSlot {
        static boolean exists(net.minecraft.world.entity.player.Player player) {
            return top.theillusivec4.curios.api.CuriosApi.getPlayerSlots(player).containsKey("flight_ring");
        }
    }
}
