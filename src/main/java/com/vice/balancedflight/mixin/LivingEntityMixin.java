package com.vice.balancedflight.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vice.balancedflight.content.flightAnchor.FlightController;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Keeps gliding without an elytra. One that is worn anyway isn't used, so it isn't damaged either. */
@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @ModifyExpressionValue(method = "updateFallFlying", at = @At(value = "INVOKE", remap = false,
        target = "Lnet/minecraft/world/item/ItemStack;canElytraFly(Lnet/minecraft/world/entity/LivingEntity;)Z"))
    private boolean balancedflight$keepGliding(boolean original) {
        return original || FlightController.canGlide((LivingEntity) (Object) this);
    }

    @WrapOperation(method = "updateFallFlying", at = @At(value = "INVOKE", remap = false,
        target = "Lnet/minecraft/world/item/ItemStack;elytraFlightTick(Lnet/minecraft/world/entity/LivingEntity;I)Z"))
    private boolean balancedflight$noElytraNeeded(ItemStack stack, LivingEntity entity, int ticks, Operation<Boolean> original) {
        return FlightController.canGlide(entity) || original.call(stack, entity, ticks);
    }
}
