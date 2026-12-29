package com.vice.balancedflight.content.flightAnchor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;

/** The beam above a powered anchor. Like a beacon's it takes the colour of glass above it, and needs a free view of the sky. */
public final class FlightBeam {
    private static final int WHITE = 0xFFFFFFFF;

    /** A piece of the beam in one colour (ARGB). The last piece goes up endlessly. */
    public record Section(int color, int height) {
    }

    private List<Section> sections = List.of();
    private List<Section> checking = new ArrayList<>();
    private int checkedY = Integer.MIN_VALUE;

    public List<Section> sections() {
        return sections;
    }

    void clear() {
        sections = List.of();
        checking = new ArrayList<>();
        checkedY = Integer.MIN_VALUE;
    }

    /** For ponder scenes, where nothing is in the way. */
    void showWhite() {
        if (sections.isEmpty())
            sections = List.of(new Section(WHITE, 1));
    }

    /** Checks the next ten blocks above the anchor, and shows the result once it got to the top. */
    void tick(Level level, BlockPos anchor) {
        if (checkedY < anchor.getY()) {
            checking = new ArrayList<>();
            checking.add(new Section(WHITE, 1));
            checkedY = anchor.getY();
        }

        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, anchor.getX(), anchor.getZ());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 10 && checkedY < surface; i++) {
            checkedY++;
            pos.set(anchor.getX(), checkedY, anchor.getZ());
            BlockState state = level.getBlockState(pos);
            Integer tint = tint(level, state, pos, anchor);
            Section last = checking.get(checking.size() - 1);

            if (tint != null && tint != last.color()) {
                // The first glass colours the beam, more glass is mixed in
                checking.add(new Section(checking.size() == 1 ? tint : average(last.color(), tint), 1));
            } else if (tint == null && state.getLightBlock(level, pos) >= 15 && !state.is(Blocks.BEDROCK)) {
                clear();
                return;
            } else {
                checking.set(checking.size() - 1, new Section(last.color(), last.height() + 1));
            }
        }

        if (checkedY >= surface) {
            sections = List.copyOf(checking);
            checkedY = Integer.MIN_VALUE;
        }
    }

    private static Integer tint(Level level, BlockState state, BlockPos pos, BlockPos anchor) {
        //? if >=1.21 {
        Integer tint = state.getBeaconColorMultiplier(level, pos, anchor);
        return tint == null ? null : tint | 0xFF000000;
        //?} else {
        /*float[] tint = state.getBeaconColorMultiplier(level, pos, anchor);
        return tint == null ? null
            : 0xFF000000 | (int) (tint[0] * 255) << 16 | (int) (tint[1] * 255) << 8 | (int) (tint[2] * 255);
        *///?}
    }

    private static int average(int a, int b) {
        // Without the lowest bit of each colour, so that nothing carries over into the next one
        return (a & b) + (((a ^ b) & 0xFEFEFEFE) >>> 1) | 0xFF000000;
    }
}
