package com.quocnam.items.weapons;

import com.quocnam.ModItems;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.LivingEntity;

public record AquaticSacredBladeConditions(boolean wet, boolean wetInOcean) {
    private static final AquaticSacredBladeConditions INACTIVE = new AquaticSacredBladeConditions(false, false);

    public static AquaticSacredBladeConditions evaluate(LivingEntity holder) {
        if (!holder.getMainHandItem().is(ModItems.AQUATIC_SACRED_BLADE.get()) || !holder.isInWaterOrRain()) {
            return INACTIVE;
        }

        boolean inOcean = holder.level().getBiome(holder.blockPosition()).is(BiomeTags.IS_OCEAN);
        return new AquaticSacredBladeConditions(true, inOcean);
    }

    public int count() {
        return (wet ? 1 : 0) + (wetInOcean ? 1 : 0);
    }
}
