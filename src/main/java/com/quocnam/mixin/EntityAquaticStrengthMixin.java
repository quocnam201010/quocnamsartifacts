package com.quocnam.mixin;

import com.quocnam.ModEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityAquaticStrengthMixin {
    @Inject(method = "isInWaterOrRain", at = @At("RETURN"), cancellable = true)
    private void quocnamsartifacts$aquaticStrengthInWaterOrRain(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()
                && (Object) this instanceof LivingEntity living
                && living.hasEffect(ModEffects.AQUATIC_STRENGTH)) {
            cir.setReturnValue(true);
        }
    }
}
