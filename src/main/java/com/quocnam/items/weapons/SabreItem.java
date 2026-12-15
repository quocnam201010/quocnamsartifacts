package com.quocnam.items.weapons;

import com.quocnam.ModItems;
import com.quocnam.QuocnamsSandbox;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = QuocnamsSandbox.MODID)
public final class SabreItem extends Item {
    public static final int MAX_CONDITIONS = 2;
    private static final AttributeModifier BIOME_BONUS = new AttributeModifier(
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "sabre_biome"),
            2.0, AttributeModifier.Operation.ADD_VALUE);
    private static final AttributeModifier RIDING_BONUS = new AttributeModifier(
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "sabre_riding"),
            2.0, AttributeModifier.Operation.ADD_VALUE);

    public SabreItem(Properties properties) {
        super(properties);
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

        updateModifier(attackDamage, BIOME_BONUS, hasBiomeBonus(holder));
        updateModifier(attackDamage, RIDING_BONUS, hasRidingBonus(holder));
    }

    public static int countConditions(LivingEntity holder) {
        return (hasBiomeBonus(holder) ? 1 : 0) + (hasRidingBonus(holder) ? 1 : 0);
    }

    private static boolean hasBiomeBonus(LivingEntity holder) {
        if (!isHeld(holder)) {
            return false;
        }

        var biome = holder.level().getBiome(holder.blockPosition());
        return biome.is(Biomes.PLAINS)
                || biome.is(Biomes.SNOWY_PLAINS)
                || biome.is(Biomes.SUNFLOWER_PLAINS)
                || biome.is(Biomes.MEADOW);
    }

    private static boolean hasRidingBonus(LivingEntity holder) {
        return isHeld(holder) && holder.getVehicle() != null;
    }

    private static boolean isHeld(LivingEntity holder) {
        return holder.getMainHandItem().is(ModItems.SABRE.get());
    }

    private static void updateModifier(AttributeInstance attackDamage, AttributeModifier modifier, boolean active) {
        if (!active) {
            attackDamage.removeModifier(modifier.id());
        } else if (!attackDamage.hasModifier(modifier.id())) {
            attackDamage.addTransientModifier(modifier);
        }
    }
}
