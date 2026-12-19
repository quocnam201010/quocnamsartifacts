package com.quocnam.items.weapons;

import com.mojang.serialization.Codec;
import com.quocnam.ModEffects;
import com.quocnam.ModItems;
import com.quocnam.QuocnamsSandbox;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = QuocnamsSandbox.MODID)
public final class AquaticSacredBladeItem extends Item {
    public static final int MAX_CONDITIONS = 2;
    public static final int MAX_CHARGES = 300;
    private static final int AQUATIC_STRENGTH_DURATION_TICKS = 3600;
    private static final AttributeModifier WET_BONUS = new AttributeModifier(
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "aquatic_sacred_blade_wet"),
            2.0, AttributeModifier.Operation.ADD_VALUE);
    private static final AttributeModifier OCEAN_BONUS = new AttributeModifier(
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "aquatic_sacred_blade_ocean"),
            2.0, AttributeModifier.Operation.ADD_VALUE);
    private static final AttachmentType<Integer> CHARGES = AttachmentType.builder(() -> 0)
            .serialize(Codec.INT.fieldOf("charges"))
            .sync((holder, recipient) -> holder == recipient, ByteBufCodecs.VAR_INT)
            .build();

    public AquaticSacredBladeItem(Properties properties) {
        super(properties.sword(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 0.0F, 22, ItemTags.IRON_TOOL_MATERIALS), 5F, -2.4f)
                .rarity(Rarity.RARE));
    }

    @SubscribeEvent
    public static void registerAttachment(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
                Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "aquatic_sacred_blade_charges"),
                () -> CHARGES);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (countCharges(player) < MAX_CHARGES) {
            return InteractionResult.PASS;
        }

        level.playSound(
                player,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.CONDUIT_ACTIVATE,
                player.getSoundSource(),
                1.0F,
                1.0F
        );

        if (!level.isClientSide()) {
            player.setData(CHARGES, 0);
            player.addEffect(new MobEffectInstance(ModEffects.AQUATIC_STRENGTH, AQUATIC_STRENGTH_DURATION_TICKS));
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.CONSUME;
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof LivingEntity holder) {
            if (!holder.level().isClientSide() && !holder.hasEffect(ModEffects.AQUATIC_STRENGTH)) {
                int interval = switch (countConditions(holder)) {
                    case 1 -> 20;
                    case 2 -> 10;
                    default -> 0;
                };
                if (interval > 0 && holder.tickCount % interval == 0) {
                    int current = countCharges(holder);
                    if (current < MAX_CHARGES) {
                        holder.setData(CHARGES, current + 1);
                    }
                }
            }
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

    public static int countCharges(LivingEntity holder) {
        Integer charges = holder.getExistingDataOrNull(CHARGES);
        return charges == null ? 0 : Math.clamp(charges, 0, MAX_CHARGES);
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
