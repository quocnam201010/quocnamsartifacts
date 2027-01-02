package com.quocnam.items.weapons;

import com.quocnam.QuocnamsArtifacts;
import com.quocnam.vfx.ParticleVfxHelper;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3d;

public final class WakizashiBItem extends WakizashiItem {
    private static final int FLASH_COUNT = 3;
    private static final int FLASH_INTERVAL_TICKS = 1;
    private static final ColorParticleOption FLASH_PARTICLE = ColorParticleOption.create(ParticleTypes.FLASH, 1.0F, 1.0F, 1.0F);


    public WakizashiBItem(Properties properties) {
        super(properties, Rarity.RARE);
    }


    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (player.isPassenger() || player.isFallFlying() || player.isInWater()) {
            return InteractionResult.PASS;
        }
        if (player.getFoodData().getFoodLevel() < 1) {
            return InteractionResult.PASS;
        }

        level.playSound(
                player,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.LUNGE_3.value(),
                player.getSoundSource(),
                1.0F,
                1.0F
        );

        if (level instanceof ServerLevel serverLevel) {
            QuocnamsArtifacts.LOGGER.info("Huss!");
            lunge(player, hand);
            ParticleVfxHelper.particleVfx(
                    serverLevel,
                    player,
                    FLASH_PARTICLE,
                    FLASH_COUNT,
                    FLASH_INTERVAL_TICKS,
                    1,
                    0.0,
                    0.0,
                    0.0,
                    0.0
            );
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void lunge(Player player, InteractionHand hand) {
        Quaternionf look = player.getLookQuaternion();
        Vector3d impulse = look.transform(0.0, 0.0, -1.0, new Vector3d())
                .mul(1.0, 1.0, 1.0)
                .mul(LUNGE_MAGNITUDE);
        player.addDeltaMovement(new Vec3(impulse.x, impulse.y, impulse.z));
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
            serverPlayer.syncVelocity = false;
        } else {
            player.syncVelocity = true;
        }
        player.applyPostImpulseGraceTime(POST_IMPULSE_GRACE_TICKS);

        ItemStack stack = player.getItemInHand(hand);
        stack.hurtAndBreak(5, player, EquipmentSlot.MAINHAND);
        player.causeFoodExhaustion(8F);
    }

}
