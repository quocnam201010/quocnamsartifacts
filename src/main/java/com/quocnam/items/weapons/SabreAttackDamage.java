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
public final class SabreAttackDamage {
    private static final AttributeModifier BIOME_BONUS = new AttributeModifier(
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "sabre_biome"),
            2.0, AttributeModifier.Operation.ADD_VALUE);
    private static final AttributeModifier RIDING_BONUS = new AttributeModifier(
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "sabre_riding"),
            2.0, AttributeModifier.Operation.ADD_VALUE);

    private SabreAttackDamage() {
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

        SabreConditions conditions = SabreConditions.evaluate(holder);
        updateModifier(attackDamage, BIOME_BONUS, conditions.inQualifyingBiome());
        updateModifier(attackDamage, RIDING_BONUS, conditions.riding());
    }

    private static void updateModifier(AttributeInstance attribute, AttributeModifier modifier, boolean active) {
        if (active == attribute.hasModifier(modifier.id())) {
            return;
        }
        if (active) {
            attribute.addTransientModifier(modifier);
        } else {
            attribute.removeModifier(modifier.id());
        }
    }
}
