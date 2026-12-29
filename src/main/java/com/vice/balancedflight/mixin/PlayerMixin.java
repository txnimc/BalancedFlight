package com.vice.balancedflight.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.vice.balancedflight.content.flightAnchor.FlightController;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Starts gliding without an elytra, on both sides. */
@Mixin(Player.class)
public class PlayerMixin {
    @ModifyExpressionValue(method = "tryToStartFallFlying", at = @At(value = "INVOKE", remap = false,
        target = "Lnet/minecraft/world/item/ItemStack;canElytraFly(Lnet/minecraft/world/entity/LivingEntity;)Z"))
    private boolean balancedflight$glide(boolean original) {
        return original || FlightController.canGlide((Player) (Object) this);
    }
}
