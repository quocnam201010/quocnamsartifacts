package com.quocnam.items.weapons;

import com.quocnam.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biomes;

public record SabreConditions(boolean inQualifyingBiome, boolean riding) {
    private static final SabreConditions INACTIVE = new SabreConditions(false, false);

    public static boolean isHoldingSabre(LivingEntity holder) {
        return holder.getMainHandItem().is(ModItems.SABRE.get());
    }

    public static SabreConditions evaluate(LivingEntity holder) {
        if (!isHoldingSabre(holder)) {
            return INACTIVE;
        }

        var biome = holder.level().getBiome(holder.blockPosition());
        boolean inQualifyingBiome = biome.is(Biomes.PLAINS)
                || biome.is(Biomes.SNOWY_PLAINS)
                || biome.is(Biomes.SUNFLOWER_PLAINS)
                || biome.is(Biomes.MEADOW);
        return new SabreConditions(inQualifyingBiome, holder.getVehicle() != null);
    }

    public int count() {
        return (inQualifyingBiome ? 1 : 0) + (riding ? 1 : 0);
    }
}
