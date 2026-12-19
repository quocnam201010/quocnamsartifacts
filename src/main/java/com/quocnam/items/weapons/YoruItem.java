package com.quocnam.items.weapons;

import com.quocnam.ModItems;
import com.quocnam.QuocnamsArtifacts;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = QuocnamsArtifacts.MODID)
public final class YoruItem extends Item {
    public static final int MAX_CONDITIONS = 2;
    private static final int DURATION_SYNC_INTERVAL_TICKS = 100;
    private static final Identifier DAMAGE_BONUS_ID =
            Identifier.fromNamespaceAndPath(QuocnamsArtifacts.MODID, "yoru_strength_damage");
    private static final Identifier SPEED_BONUS_ID =
            Identifier.fromNamespaceAndPath(QuocnamsArtifacts.MODID, "yoru_strength_speed");

    public YoruItem(Properties properties) {
        super(properties.sword(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 1000, 6.0F, 0.0F, 22, ItemTags.IRON_TOOL_MATERIALS), 9F, -3.9f)
                .rarity(Rarity.EPIC)
                .component(DataComponents.MINIMUM_ATTACK_CHARGE, 0.80F));
    }

    public static int countConditions(LivingEntity holder) {
        if (!(holder instanceof Player || holder instanceof Mob)) {
            return 0;
        }

        MobEffectInstance strength = getStrengthIfHoldingYoru(holder);
        if (strength == null) {
            return 0;
        }
        return strength.getAmplifier() == 0 ? 1 : MAX_CONDITIONS;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMobTickPre(EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof Mob mob && !mob.level().isClientSide()) {
            drainStrength(mob);
            refreshBonuses(mob);
        }
    }
// TODO: review whether to add this check:
//  can't decide whether this could be redundant
//    @SubscribeEvent
//    public static void onMobTickPost(EntityTickEvent.Post event) {
//        if (event.getEntity() instanceof Mob mob) {
//            refreshBonuses(mob);
//        }
//    }

    @SubscribeEvent
    public static void onPlayerTickPre(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() || player.isLocalPlayer()) {
            drainStrength(player);
            refreshBonuses(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerTickPost(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer serverPlayer && player.tickCount % DURATION_SYNC_INTERVAL_TICKS == 0) {
            syncStrengthDuration(serverPlayer, getStrengthIfHoldingYoru(player));
        }
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        LivingEntity holder = event.getEntity();
        if (event.getSlot() != EquipmentSlot.MAINHAND || !(holder instanceof Player || holder instanceof Mob)) {
            return;
        }

        refreshBonuses(holder);
        if (holder instanceof ServerPlayer serverPlayer
                && event.getFrom().is(ModItems.YORU.get()) != event.getTo().is(ModItems.YORU.get())) {
            syncStrengthDuration(serverPlayer, holder.getEffect(MobEffects.STRENGTH));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerAttack(AttackEntityEvent event) {
        refreshBonuses(event.getEntity());
    }
    // i guess 3AM me was not being elegant
    private static MobEffectInstance getStrengthIfHoldingYoru(LivingEntity holder) {
        if (!holder.isAlive() || !holder.getMainHandItem().is(ModItems.YORU.get())) {
            return null;
        }

        MobEffectInstance strength = holder.getEffect(MobEffects.STRENGTH);
        if (strength == null || strength.getAmplifier() < 0 || strength.getDuration() == 0) {
            return null;
        }
        return strength;
    }

    private static void drainStrength(LivingEntity holder) {
        MobEffectInstance strength = getStrengthIfHoldingYoru(holder);
        // leave the final tick to vanilla so it can expire the effect
        if (strength != null && strength.getDuration() > 1) {
            strength.tickDownDuration();
        }
    }

    private static void syncStrengthDuration(ServerPlayer player, MobEffectInstance strength) {
        if (strength != null && strength.getDuration() > 0 && player.connection != null) {
            player.connection.send(new ClientboundUpdateMobEffectPacket(player.getId(), strength, false));
        }
    }

    private static void refreshBonuses(LivingEntity holder) {
        if (holder.level().isClientSide()) {
            return;
        }

        int conditions = countConditions(holder);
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
        updateModifier(holder.getAttribute(Attributes.ATTACK_DAMAGE), DAMAGE_BONUS_ID, damageBonus);
        updateModifier(holder.getAttribute(Attributes.ATTACK_SPEED), SPEED_BONUS_ID, attackSpeedBonus);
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
