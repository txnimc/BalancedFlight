package com.vice.balancedflight.content.flightAnchor;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.vice.balancedflight.AllContent;
import com.vice.balancedflight.BalancedFlight;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Create's "hold W to ponder" for the anchor. The texts have to match balancedflight.ponder.* in the language file. */
public final class FlightAnchorPonder implements PonderPlugin {
    private static final ResourceLocation ANCHOR = BalancedFlight.id("flight_anchor");

    @Override
    public String getModId() {
        return BalancedFlight.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(ANCHOR).addStoryBoard("flight_anchor", FlightAnchorPonder::scene, ANCHOR);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(ANCHOR)
            .item(AllContent.FLIGHT_ANCHOR_ITEM.get())
            .title("Flight Anchor")
            .description("Powered flight with Rotational Force")
            .addToIndex()
            .register();
        helper.addToTag(ANCHOR).add(ANCHOR);
    }

    private static void scene(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("flight_anchor", "Powered flight with Rotational Force");
        scene.configureBasePlate(1, 0, 5);
        Vec3 anchor = util.vector().centerOf(3, 1, 2);

        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.world().showSection(util.select().layer(1), Direction.UP);
        scene.world().setKineticSpeed(util.select().everywhere(), 0);
        scene.overlay().showText(90).placeNearTarget().pointAt(anchor)
            .text("The flight anchor requires an immense amount of power to operate.");
        scene.idle(100);

        scene.world().setKineticSpeed(util.select().everywhere(), 32);
        scene.overlay().showText(90).placeNearTarget().pointAt(anchor)
            .text("For each RPM, you will be able to fly one block around the anchor.");
        scene.idle(100);

        scene.world().setKineticSpeed(util.select().everywhere(), 128);
        scene.overlay().showText(90).placeNearTarget().pointAt(anchor)
            .text("Higher speeds cover a much higher surface area.");
        scene.idle(100);
        scene.markAsFinished();
    }
}
