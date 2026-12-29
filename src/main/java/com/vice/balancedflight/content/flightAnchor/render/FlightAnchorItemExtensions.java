package com.vice.balancedflight.content.flightAnchor.render;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Has the anchor item drawn by {@link FlightAnchorItemRenderer}. */
public final class FlightAnchorItemExtensions implements IClientItemExtensions {
    private FlightAnchorItemRenderer renderer;

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        // Made at first use, when the game's renderers exist
        if (renderer == null)
            renderer = new FlightAnchorItemRenderer();
        return renderer;
    }
}
