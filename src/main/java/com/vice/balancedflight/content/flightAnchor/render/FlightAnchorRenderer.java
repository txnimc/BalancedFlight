package com.vice.balancedflight.content.flightAnchor.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.vice.balancedflight.content.flightAnchor.FlightAnchorBlock;
import com.vice.balancedflight.content.flightAnchor.FlightAnchorEntity;
import com.vice.balancedflight.content.flightAnchor.FlightBeam;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

import java.util.List;

/** Draws the anchor (GeckoLib), its two shafts once it has unfolded, and the beam. */
public class FlightAnchorRenderer extends GeoBlockRenderer<FlightAnchorEntity> {
    private static final int VIEW_DISTANCE = 256;
    /** The shafts appear when the anchor has folded open around them, and take a moment to slide out. */
    private static final float SHAFTS_APPEAR = 25, SHAFTS_OUT = 5;

    public FlightAnchorRenderer() {
        super(new FlightAnchorModel<>());
    }

    @Override
    public void defaultRender(PoseStack pose, FlightAnchorEntity anchor, MultiBufferSource buffers, @Nullable RenderType type,
                              @Nullable VertexConsumer buffer, float yaw, float partialTick, int light) {
        super.defaultRender(pose, anchor, buffers, type, buffer, yaw, partialTick, light);
        if (!(anchor.getBlockState().getBlock() instanceof FlightAnchorBlock block))
            return;

        float time = AnimationTickHolder.getRenderTime(anchor.getLevel());
        float out = Mth.clamp((time - anchor.placedRenderTime() - SHAFTS_APPEAR) / SHAFTS_OUT, 0, 1);
        if (out > 0)
            renderShafts(anchor, block.getRotationAxis(anchor.getBlockState()), out, pose, buffers, light);
        renderBeam(anchor, partialTick, pose, buffers);
    }

    private static void renderShafts(FlightAnchorEntity anchor, Direction.Axis axis, float out, PoseStack pose, MultiBufferSource buffers, int light) {
        BlockState state = anchor.getBlockState();
        float angle = KineticBlockEntityRenderer.getAngleForBe(anchor, anchor.getBlockPos(), axis);

        pose.pushPose();
        float center = (1 - out) * 0.5F;
        if (axis == Direction.Axis.X) {
            pose.translate(center, 0, 0);
            pose.scale(out, 1, 1);
        } else {
            pose.translate(0, 0, center);
            pose.scale(1, 1, out);
        }
        for (Direction.AxisDirection side : Direction.AxisDirection.values()) {
            SuperByteBuffer shaft = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.get(side, axis));
            KineticBlockEntityRenderer.kineticRotationTransform(shaft, anchor, axis, angle, light)
                .renderInto(pose, buffers.getBuffer(RenderType.solid()));
        }
        pose.popPose();
    }

    private static void renderBeam(FlightAnchorEntity anchor, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        List<FlightBeam.Section> sections = anchor.beam().sections();
        long time = AnimationTickHolder.getTicks(anchor.getLevel());
        int y = 0;
        for (int i = 0; i < sections.size(); i++) {
            FlightBeam.Section section = sections.get(i);
            int height = i == sections.size() - 1 ? BeaconRenderer.MAX_RENDER_Y : section.height();
            //? if >=1.21 {
            int color = section.color();
            //?} else {
            /*float[] color = {(section.color() >> 16 & 255) / 255F, (section.color() >> 8 & 255) / 255F, (section.color() & 255) / 255F};
            *///?}
            BeaconRenderer.renderBeaconBeam(pose, buffers, BeaconRenderer.BEAM_LOCATION, partialTick, 1.0F, time, y, height, color, 0.2F, 0.25F);
            y += section.height();
        }
    }

    @Override
    public boolean shouldRenderOffScreen(FlightAnchorEntity anchor) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return VIEW_DISTANCE;
    }

    /** By horizontal distance, like a beacon: the beam is seen from far above and below. */
    @Override
    public boolean shouldRender(FlightAnchorEntity anchor, Vec3 camera) {
        return Vec3.atCenterOf(anchor.getBlockPos()).multiply(1, 0, 1).closerThan(camera.multiply(1, 0, 1), getViewDistance());
    }

    //? if >=1.21 {
    @Override
    public AABB getRenderBoundingBox(FlightAnchorEntity anchor) {
        return anchor.renderBox();
    }
    //?}
}
