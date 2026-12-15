package com.quocnam.items.weapons;

import com.quocnam.ModItems;
import com.quocnam.QuocnamsSandbox;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = QuocnamsSandbox.MODID)
public final class YoruItem extends Item {
    public static final int MAX_CONDITIONS = 2;
    private static final Identifier DAMAGE_BONUS_ID =
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "yoru_strength_damage");
    private static final Identifier SPEED_BONUS_ID =
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "yoru_strength_speed");

    public YoruItem(Properties properties) {
        super(properties);
    }

    public static int countConditions(LivingEntity holder) {
        if (!(holder instanceof Player) || !holder.isAlive() || !holder.getMainHandItem().is(ModItems.YORU.get())) {
            return 0;
        }

        MobEffectInstance strength = holder.getEffect(MobEffects.STRENGTH);
        if (strength == null || strength.getAmplifier() < 0) {
            return 0;
        }
        return strength.getAmplifier() == 0 ? 1 : MAX_CONDITIONS;
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof Player player) {
            refreshBonuses(player);
        }
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() == EquipmentSlot.MAINHAND && event.getEntity() instanceof Player player) {
            refreshBonuses(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerAttack(AttackEntityEvent event) {
        refreshBonuses(event.getEntity());
    }

    private static void refreshBonuses(Player player) {
        if (player.level().isClientSide()) {
            return;
        }

        int conditions = countConditions(player);
        double damageBonus = switch (conditions) {
            case 1 -> 3.0;
            case 2 -> 5.0;
            default -> 0.0;
        };
        double attackSpeedBonus = switch (conditions) {
            case 1 -> 1.0;
            case 2 -> 1.5;
            default -> 0.0;
        };
        updateModifier(player.getAttribute(Attributes.ATTACK_DAMAGE), DAMAGE_BONUS_ID, damageBonus);
        updateModifier(player.getAttribute(Attributes.ATTACK_SPEED), SPEED_BONUS_ID, attackSpeedBonus);
    }

    private static void updateModifier(AttributeInstance attribute, Identifier id, double amount) {
        if (attribute == null) {
            return;
        }
        if (amount == 0.0) {
            attribute.removeModifier(id);
            return;
        }

        AttributeModifier current = attribute.getModifier(id);
        if (current == null || current.amount() != amount) {
            attribute.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }
}
