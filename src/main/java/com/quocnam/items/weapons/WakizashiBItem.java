package com.quocnam.items.weapons;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3d;

public final class WakizashiBItem extends WakizashiItem {


    public WakizashiBItem(Properties properties) {
        super(properties, Rarity.RARE);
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
