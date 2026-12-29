package com.vice.balancedflight.content.flightAnchor;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class FlightAnchorEntity extends KineticBlockEntity implements GeoBlockEntity {
    private static final RawAnimation DEPLOY = RawAnimation.begin().then("animation.flight_anchor.deploy", Animation.LoopType.PLAY_ONCE);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final FlightBeam beam = new FlightBeam();
    private boolean active;
    private float networkStress = Float.NaN;
    private float placedRenderTime;

    public FlightAnchorEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (level.isClientSide)
            placedRenderTime = AnimationTickHolder.getRenderTime(level);
    }

    @Override
    public void tick() {
        super.tick();

        if (!level.isClientSide)
            followStressSetting();

        boolean wasActive = active;
        active = isSpeedRequirementFulfilled() && getSpeed() != 0;

        if (isVirtual()) {
            if (active)
                beam.showWhite();
            return;
        }

        if (active != wasActive) {
            playSound(active ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE);
            if (!active)
                beam.clear();
        }

        if (!level.isClientSide) {
            if (active)
                ActiveAnchors.add(this);
            else
                ActiveAnchors.remove(this);
        }

        if (active) {
            beam.tick(level, worldPosition);
            if (level.getGameTime() % 80L == 0L && !beam.sections().isEmpty())
                playSound(SoundEvents.BEACON_AMBIENT);
        }
    }

    /** The config can change while the anchor is running, and a loaded network still has the stress it was saved with. */
    private void followStressSetting() {
        if (!hasNetwork())
            return;

        float stress = calculateStressApplied();
        if (stress != networkStress) {
            networkStress = stress;
            getOrCreateNetwork().updateStressFor(this, stress);
        }
    }

    private void playSound(SoundEvent sound) {
        // Without a player this only does something on the server, which sends it to everyone nearby
        level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    /** Broken, moved by a contraption, or in a chunk that is unloaded. */
    @Override
    public void invalidate() {
        super.invalidate();
        ActiveAnchors.remove(this);
    }

    public boolean isActive() {
        return active;
    }

    public FlightBeam beam() {
        return beam;
    }

    /** Client: the time at which the anchor appeared and started to unfold. */
    public float placedRenderTime() {
        return placedRenderTime;
    }

    /**
     * Everything that is drawn, with the beam. The box stays centred on the block, because Sable looks at its centre to
     * find out which ship it belongs to.
     */
    public AABB renderBox() {
        return new AABB(worldPosition).expandTowards(0, 1024, 0);
    }

    //? if <1.21 {
    /*@Override
    protected AABB createRenderBoundingBox() {
        return renderBox();
    }
    *///?}

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, state -> state.setAndContinue(DEPLOY)));
    }

    /** Ponder scenes pause the game. */
    @Override
    public boolean shouldPlayAnimsWhileGamePaused() {
        return true;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
