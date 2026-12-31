package com.quocnam.items.weapons;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3d;

public class WakizashiItem extends Item {
    protected static final double LUNGE_MAGNITUDE = 0.458 * 4.5; // Lunge 4 equivalent
    protected static final int POST_IMPULSE_GRACE_TICKS = 10;

    public WakizashiItem(Properties properties) {
        super(properties);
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

        if (!level.isClientSide()) {
            lunge(player, hand);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
    public void lunge(Player player, InteractionHand hand) {
        Quaternionf look = player.getLookQuaternion();
        Vector3d impulse = look.transform(0.0, 0.0, -1.0, new Vector3d())
                .mul(1.0, 0.0, 1.0)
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
        player.causeFoodExhaustion(4F);
    }
}
