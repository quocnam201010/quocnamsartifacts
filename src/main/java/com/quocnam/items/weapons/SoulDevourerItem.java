package com.quocnam.items.weapons;

import com.quocnam.ModItems;
import com.quocnam.QuocnamsArtifacts;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = QuocnamsArtifacts.MODID)
public final class SoulDevourerItem extends Item {
    public static final int MAX_STACKS = 5;
    private static final int DAMAGE_PER_STACK = 2;
    private static final int STACK_DURATION_TICKS = 100;
    private static final Identifier BONUS_ID =
            Identifier.fromNamespaceAndPath(QuocnamsArtifacts.MODID, "soul_devourer_bonus");
    private static final StreamCodec<RegistryFriendlyByteBuf, Combo> COMBO_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Combo::stacks,
            ByteBufCodecs.VAR_LONG, Combo::expiresAt,
            Combo::new
    );
    private static final AttachmentType<Combo> COMBO = AttachmentType.builder(() -> new Combo(0, 0))
            .sync((holder, recipient) -> holder == recipient, COMBO_CODEC)
            .build();

    private record Combo(int stacks, long expiresAt) {
    }

    public SoulDevourerItem(Properties properties) {
        super(properties.sword(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 0.0F, 22, ItemTags.IRON_TOOL_MATERIALS), 5F, -2.4f)
                .rarity(Rarity.UNCOMMON)
                .component(DataComponents.MINIMUM_ATTACK_CHARGE, 0.90F));
    }

    @SubscribeEvent
    public static void registerAttachment(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
                Identifier.fromNamespaceAndPath(QuocnamsArtifacts.MODID, "soul_devourer_combo"),
                () -> COMBO);
    }

    public static int countStacks(LivingEntity holder) {
        Combo combo = holder.getExistingDataOrNull(COMBO);
        return combo == null ? 0 : combo.stacks();
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean validTarget = target instanceof Mob || target instanceof Player;
        if (attacker.level().isClientSide() || !attacker.isAlive() || !validTarget
                || target == attacker || attacker.getMainHandItem() != stack) {
            return;
        }

        AttributeInstance attackDamage = attacker.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage == null) {
            return;
        }

        long now = attacker.level().getGameTime();
        Combo combo = attacker.getExistingDataOrNull(COMBO);
        int previousStacks = combo != null && now < combo.expiresAt() ? combo.stacks() : 0;
        int stacks = Math.min(previousStacks + 1, MAX_STACKS);
        attacker.setData(COMBO, new Combo(stacks, now + STACK_DURATION_TICKS));
        updateModifier(attackDamage, stacks);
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

    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event) {
        refreshBonus(event.getEntity());
    }

    private static void refreshBonus(LivingEntity holder) {
        if (holder.level().isClientSide()) {
            return;
        }

        Combo combo = holder.getExistingDataOrNull(COMBO);
        if (combo == null) {
            return;
        }
        int stacks = 0;
        if (!holder.isAlive() || holder.level().getGameTime() >= combo.expiresAt()) {
            holder.removeData(COMBO);
        } else if (holder.getMainHandItem().is(ModItems.SOUL_DEVOURER.get())) {
            stacks = combo.stacks();
        }

        AttributeInstance attackDamage = holder.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage != null) {
            updateModifier(attackDamage, stacks);
        }
    }

    private static void updateModifier(AttributeInstance attackDamage, int stacks) {
        AttributeModifier current = attackDamage.getModifier(BONUS_ID);
        if (stacks == 0) {
            if (current != null) {
                attackDamage.removeModifier(BONUS_ID);
            }
        } else {
            int bonus = stacks * DAMAGE_PER_STACK;
            if (current == null || current.amount() != bonus) {
                attackDamage.addOrUpdateTransientModifier(
                        new AttributeModifier(BONUS_ID, bonus, AttributeModifier.Operation.ADD_VALUE));
            }
        }
    }
}
