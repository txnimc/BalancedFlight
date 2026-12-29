package com.vice.balancedflight;

import com.vice.balancedflight.content.angelRing.FlightRing;
import com.vice.balancedflight.content.flightAnchor.FlightAnchorBlock;
import com.vice.balancedflight.content.flightAnchor.FlightAnchorEntity;
import com.vice.balancedflight.content.flightAnchor.FlightAnchorItem;
import com.vice.balancedflight.foundation.network.FlightState;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

//? if neoforge {
import com.mojang.serialization.MapCodec;
import com.vice.balancedflight.foundation.recipe.FlightRingEnabledCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
//?} else {
/*import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
*///?}

/** Everything this mod registers. */
public final class AllContent {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, BalancedFlight.MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, BalancedFlight.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, BalancedFlight.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BalancedFlight.MODID);

    public static final Supplier<FlightAnchorBlock> FLIGHT_ANCHOR = BLOCKS.register("flight_anchor",
        () -> new FlightAnchorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(10)
            .sound(SoundType.NETHERITE_BLOCK).noOcclusion()));

    public static final Supplier<FlightAnchorItem> FLIGHT_ANCHOR_ITEM = ITEMS.register("flight_anchor",
        () -> new FlightAnchorItem(FLIGHT_ANCHOR.get(), new Item.Properties().stacksTo(1)));

    public static final Supplier<FlightRing> ASCENDED_FLIGHT_RING = ITEMS.register("ascended_flight_ring",
        () -> new FlightRing(new Item.Properties().stacksTo(1)));

    public static final Supplier<BlockEntityType<FlightAnchorEntity>> FLIGHT_ANCHOR_ENTITY = BLOCK_ENTITIES.register("flight_anchor",
        () -> BlockEntityType.Builder.of(AllContent::newAnchor, FLIGHT_ANCHOR.get()).build(null));

    public static final Supplier<CreativeModeTab> TAB = TABS.register("base", () -> CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.balancedflight.base"))
        .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
        .icon(() -> new ItemStack(FLIGHT_ANCHOR_ITEM.get()))
        .displayItems((parameters, output) -> {
            output.accept(FLIGHT_ANCHOR_ITEM.get());
            if (FlightState.shown().ringEnabled())
                output.accept(ASCENDED_FLIGHT_RING.get());
        })
        .build());

    //? if neoforge {
    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
        DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, BalancedFlight.MODID);

    static {
        CONDITIONS.register("flight_ring_enabled", () -> FlightRingEnabledCondition.CODEC);
    }
    //?}

    private AllContent() {
    }

    private static FlightAnchorEntity newAnchor(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return new FlightAnchorEntity(FLIGHT_ANCHOR_ENTITY.get(), pos, state);
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        TABS.register(modBus);
        //? if neoforge
        CONDITIONS.register(modBus);
    }
}
