package com.quocnam.items.weapons;

import com.quocnam.ModItems;
import com.quocnam.QuocnamsSandbox;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = QuocnamsSandbox.MODID)
public final class AquaticSacredBladeItem extends Item {
    public static final int MAX_CONDITIONS = 2;
    private static final AttributeModifier WET_BONUS = new AttributeModifier(
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "aquatic_sacred_blade_wet"),
            2.0, AttributeModifier.Operation.ADD_VALUE);
    private static final AttributeModifier OCEAN_BONUS = new AttributeModifier(
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "aquatic_sacred_blade_ocean"),
            2.0, AttributeModifier.Operation.ADD_VALUE);

    public AquaticSacredBladeItem(Properties properties) {
        super(properties);
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof LivingEntity holder) {
            refreshBonus(holder);
        }
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() == EquipmentSlot.MAINHAND) {
            refreshBonus(event.getEntity());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerAttack(AttackEntityEvent event) {
        refreshBonus(event.getEntity());
    }

    private static void refreshBonus(LivingEntity holder) {
        if (holder.level().isClientSide()) {
            return;
        }

        AttributeInstance attackDamage = holder.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage == null) {
            return;
        }

        updateModifier(attackDamage, WET_BONUS, hasWetBonus(holder));
        updateModifier(attackDamage, OCEAN_BONUS, hasOceanBonus(holder));
    }

    public static int countConditions(LivingEntity holder) {
        return (hasWetBonus(holder) ? 1 : 0) + (hasOceanBonus(holder) ? 1 : 0);
    }

    private static boolean hasWetBonus(LivingEntity holder) {
        return holder.getMainHandItem().is(ModItems.AQUATIC_SACRED_BLADE.get()) && holder.isInWaterOrRain();
    }

    private static boolean hasOceanBonus(LivingEntity holder) {
        return hasWetBonus(holder) && holder.level().getBiome(holder.blockPosition()).is(BiomeTags.IS_OCEAN);
    }

    private static void updateModifier(AttributeInstance attackDamage, AttributeModifier modifier, boolean active) {
        if (!active) {
            attackDamage.removeModifier(modifier.id());
        } else if (!attackDamage.hasModifier(modifier.id())) {
            attackDamage.addTransientModifier(modifier);
        }
    }
}
