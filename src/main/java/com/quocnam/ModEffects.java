package com.quocnam;

import com.quocnam.MobEffects.AquaticStrengthEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, QuocnamsArtifacts.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> AQUATIC_STRENGTH =
            MOB_EFFECTS.register("aquatic_strength", AquaticStrengthEffect::new);
    private ModEffects() {
    }
}
