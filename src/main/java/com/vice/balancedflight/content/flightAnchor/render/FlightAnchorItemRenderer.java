package com.vice.balancedflight.content.flightAnchor.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.vice.balancedflight.AllContent;
import com.vice.balancedflight.content.flightAnchor.FlightAnchorItem;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/** The anchor as an item, with its shafts turning. */
public class FlightAnchorItemRenderer extends GeoItemRenderer<FlightAnchorItem> {
    private static final float SPEED = 32;

    public FlightAnchorItemRenderer() {
        super(new FlightAnchorModel<>());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        super.renderByItem(stack, context, pose, buffers, light, overlay);

        BlockState state = AllContent.FLIGHT_ANCHOR.get().defaultBlockState();
        Direction.Axis axis = AllContent.FLIGHT_ANCHOR.get().getRotationAxis(state);
        float angle = (float) Math.toRadians(AnimationTickHolder.getRenderTime() * SPEED * 3 / 10 % 360);

        pose.pushPose();
        pose.translate(0, 0.5, 0);
        for (Direction.AxisDirection side : Direction.AxisDirection.values()) {
            // The item sheet, not RenderType.solid(): that one is for chunks and doesn't draw right in the hotbar
            CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.get(side, axis))
                .light(light)
                .rotateCentered(angle, Direction.get(Direction.AxisDirection.POSITIVE, axis))
                .renderInto(pose, buffers.getBuffer(Sheets.solidBlockSheet()));
        }
        pose.popPose();
    }
}
