package com.vice.balancedflight.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.vice.balancedflight.content.flightAnchor.FlightController;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Jumping in the air starts gliding, as it does with an elytra. */
@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", remap = false,
        target = "Lnet/minecraft/world/item/ItemStack;canElytraFly(Lnet/minecraft/world/entity/LivingEntity;)Z"))
    private boolean balancedflight$glide(boolean original) {
        return original || FlightController.canGlide((LocalPlayer) (Object) this);
    }
}
