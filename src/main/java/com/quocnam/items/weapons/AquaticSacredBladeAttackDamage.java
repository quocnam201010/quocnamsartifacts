package com.quocnam.items.weapons;

import com.quocnam.QuocnamsSandbox;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = QuocnamsSandbox.MODID)
public final class AquaticSacredBladeAttackDamage {
    private static final AttributeModifier WET_BONUS = new AttributeModifier(
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "aquatic_sacred_blade_wet"),
            2.0, AttributeModifier.Operation.ADD_VALUE);
    private static final AttributeModifier OCEAN_BONUS = new AttributeModifier(
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "aquatic_sacred_blade_ocean"),
            2.0, AttributeModifier.Operation.ADD_VALUE);

    private AquaticSacredBladeAttackDamage() {
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity holder) || holder.level().isClientSide()) {
            return;
        }

        AttributeInstance attackDamage = holder.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage == null) {
            return;
        }

        AquaticSacredBladeConditions conditions = AquaticSacredBladeConditions.evaluate(holder);
        updateModifier(attackDamage, WET_BONUS, conditions.wet());
        updateModifier(attackDamage, OCEAN_BONUS, conditions.wetInOcean());
    }

    private static void updateModifier(AttributeInstance attribute, AttributeModifier modifier, boolean active) {
        if (!active) {
            attribute.removeModifier(modifier.id());
        } else if (!attribute.hasModifier(modifier.id())) {
            attribute.addTransientModifier(modifier);
        }
    }
}
