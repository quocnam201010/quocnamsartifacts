package com.quocnam.vfx;

import com.quocnam.QuocnamsArtifacts;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;

@EventBusSubscriber(modid = QuocnamsArtifacts.MODID)
public final class ParticleVfxHelper {
    private static final Map<UUID, List<ActiveVfx>> ACTIVE_EFFECTS = new HashMap<>();

    private ParticleVfxHelper() {
    }

    public static void firstParticle(
            ServerLevel level,
            Entity target,
            int repeatCount,
            int intervalTicks,
            BiConsumer<ServerLevel, Entity> action
    ) {
        if (repeatCount <= 0) {
            return;
        }
        action.accept(level, target);

        if (repeatCount > 1) {
            int nextTick = level.getServer().getTickCount() + intervalTicks;
            ACTIVE_EFFECTS
                    .computeIfAbsent(target.getUUID(), id -> new ArrayList<>())
                    .add(new ActiveVfx(repeatCount - 1, intervalTicks, nextTick, action));
        }
    }

    /**
     * @param repeatCount: 1 means once, 2 means twice
     */
    public static void particleVfx(

            ServerLevel level,
            Entity target,
            ParticleOptions particle,
            int repeatCount,
            int intervalTicks,
            int particleCount,
            double xSpread,
            double ySpread,
            double zSpread,
            double speed
    ) {
        firstParticle(level, target, repeatCount, intervalTicks, (serverLevel, entity) -> {
                    serverLevel.sendParticles(
                            particle,
                            entity.getX(),
                            entity.getY(),
                            entity.getZ(),
                            particleCount,
                            xSpread,
                            ySpread,
                            zSpread,
                            speed
                    );
                    QuocnamsArtifacts.LOGGER.info(String.valueOf(entity.position()));
                }
        );
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        List<ActiveVfx> effects = ACTIVE_EFFECTS.get(entity.getUUID());
        if (effects == null) {
            return;
        }

        if (!entity.isAlive() || entity.isRemoved()) {
            ACTIVE_EFFECTS.remove(entity.getUUID());
            return;
        }

        int currentTick = serverLevel.getServer().getTickCount();
        Iterator<ActiveVfx> iterator = effects.iterator();
        while (iterator.hasNext()) {
            ActiveVfx vfx = iterator.next();
            if (currentTick < vfx.nextTick) continue;
            
            vfx.action.accept(serverLevel, entity);
            vfx.remaining--;
            if (vfx.remaining <= 0) {
                iterator.remove();
            } else {
                vfx.nextTick = currentTick + vfx.intervalTicks;
            }
        }

        if (effects.isEmpty()) {
            ACTIVE_EFFECTS.remove(entity.getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE_EFFECTS.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        ACTIVE_EFFECTS.clear();
    }

    private static final class ActiveVfx {
        int remaining;
        final int intervalTicks;
        int nextTick;
        final BiConsumer<ServerLevel, Entity> action;

        private ActiveVfx(int remaining, int intervalTicks, int nextTick, BiConsumer<ServerLevel, Entity> action) {
            this.remaining = remaining;
            this.intervalTicks = intervalTicks;
            this.nextTick = nextTick;
            this.action = action;
        }
    }
}
