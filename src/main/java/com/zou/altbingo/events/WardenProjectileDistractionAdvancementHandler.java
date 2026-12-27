package com.zou.altbingo.events;

import com.zou.altbingo.AltBingo;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationInfo;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.VanillaGameEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = AltBingo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WardenProjectileDistractionAdvancementHandler {
    private static final ResourceLocation ADVANCEMENT_ID =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MODID, "hide_and_seek");
    private static final String CRITERION = "distract_warden_with_projectile";
    private static final long MAX_VIBRATION_TRAVEL_TICKS = 18L;
    private static final double WARDEN_LISTENER_RADIUS = 18.0;
    private static final Map<UUID, List<PendingProjectileNoise>> PENDING_NOISES = new HashMap<>();

    private WardenProjectileDistractionAdvancementHandler() {
    }

    @SubscribeEvent
    public static void onProjectileLand(VanillaGameEvent event) {
        if (event.getVanillaEvent() != GameEvent.PROJECTILE_LAND
                || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getCause() instanceof Projectile projectile)
                || !isSupportedProjectile(projectile)
                || !(projectile.getOwner() instanceof ServerPlayer player)
                || player.serverLevel() != level) {
            return;
        }

        pruneExpiredNoises();
        var position = event.getEventPosition();
        AABB searchArea = new AABB(
                position.x - WARDEN_LISTENER_RADIUS,
                position.y - WARDEN_LISTENER_RADIUS,
                position.z - WARDEN_LISTENER_RADIUS,
                position.x + WARDEN_LISTENER_RADIUS,
                position.y + WARDEN_LISTENER_RADIUS,
                position.z + WARDEN_LISTENER_RADIUS);

        for (Warden warden : level.getEntitiesOfClass(Warden.class, searchArea)) {
            if (warden.getVibrationData().getCurrentVibration() != null
                    || warden.getBrain().hasMemoryValue(MemoryModuleType.VIBRATION_COOLDOWN)) {
                continue;
            }

            PendingProjectileNoise noise = new PendingProjectileNoise(
                    level,
                    projectile.getUUID(),
                    player.getUUID(),
                    level.getGameTime(),
                    warden.getBrain().getTimeUntilExpiry(MemoryModuleType.RECENT_PROJECTILE),
                    warden.getAngerManagement().getActiveAnger(player));
            PENDING_NOISES.computeIfAbsent(warden.getUUID(), ignored -> new ArrayList<>()).add(noise);
        }
    }

    @SubscribeEvent
    public static void onWardenTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Warden warden)
                || !(warden.level() instanceof ServerLevel level)) {
            return;
        }

        List<PendingProjectileNoise> noises = PENDING_NOISES.get(warden.getUUID());
        if (noises == null) {
            return;
        }

        long gameTime = level.getGameTime();
        VibrationInfo currentVibration = warden.getVibrationData().getCurrentVibration();
        long recentProjectileTicks = warden.getBrain()
                .getTimeUntilExpiry(MemoryModuleType.RECENT_PROJECTILE);
        Iterator<PendingProjectileNoise> iterator = noises.iterator();
        while (iterator.hasNext()) {
            PendingProjectileNoise noise = iterator.next();
            long elapsedTicks = gameTime - noise.gameTime();
            if (noise.level() != level || elapsedTicks < 0
                    || elapsedTicks > MAX_VIBRATION_TRAVEL_TICKS) {
                iterator.remove();
                continue;
            }

            if (matches(currentVibration, noise)) {
                noise.markScheduled();
                continue;
            }

            boolean recentProjectileReceived = warden.getBrain()
                    .hasMemoryValue(MemoryModuleType.RECENT_PROJECTILE)
                    && recentProjectileTicks > noise.previousRecentProjectileTicks();
            boolean vibrationWasReceived = noise.wasScheduled() || elapsedTicks <= 1L;
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(noise.playerId());
            if (player == null || player.serverLevel() != level) {
                iterator.remove();
                continue;
            }

            int currentAnger = warden.getAngerManagement().getActiveAnger(player);
            boolean angerIncreased = currentAnger > noise.previousAnger()
                    || currentAnger == 150 && noise.previousAnger() == 150;
            if (!recentProjectileReceived || !vibrationWasReceived || !angerIncreased) {
                continue;
            }

            award(player);
            PENDING_NOISES.remove(warden.getUUID());
            return;
        }

        if (noises.isEmpty()) {
            PENDING_NOISES.remove(warden.getUUID());
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            pruneExpiredNoises();
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING_NOISES.clear();
    }

    private static boolean isSupportedProjectile(Projectile projectile) {
        return projectile instanceof ThrownEgg
                || projectile instanceof Snowball
                || projectile instanceof AbstractArrow && !(projectile instanceof ThrownTrident);
    }

    private static boolean matches(VibrationInfo vibration, PendingProjectileNoise noise) {
        return vibration != null
                && vibration.gameEvent() == GameEvent.PROJECTILE_LAND
                && noise.projectileId().equals(vibration.uuid())
                && noise.playerId().equals(vibration.projectileOwnerUuid());
    }

    private static void pruneExpiredNoises() {
        Iterator<Map.Entry<UUID, List<PendingProjectileNoise>>> entries =
                PENDING_NOISES.entrySet().iterator();
        while (entries.hasNext()) {
            List<PendingProjectileNoise> noises = entries.next().getValue();
            noises.removeIf(noise -> noise.level().getGameTime() - noise.gameTime()
                    > MAX_VIBRATION_TRAVEL_TICKS);
            if (noises.isEmpty()) {
                entries.remove();
            }
        }
    }

    private static void award(ServerPlayer player) {
        Advancement advancement = player.getServer().getAdvancements().getAdvancement(ADVANCEMENT_ID);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", ADVANCEMENT_ID);
            return;
        }
        player.getAdvancements().award(advancement, CRITERION);
    }

    private static final class PendingProjectileNoise {
        private final ServerLevel level;
        private final UUID projectileId;
        private final UUID playerId;
        private final long gameTime;
        private final long previousRecentProjectileTicks;
        private final int previousAnger;
        private boolean scheduled;

        private PendingProjectileNoise(
                ServerLevel level,
                UUID projectileId,
                UUID playerId,
                long gameTime,
                long previousRecentProjectileTicks,
                int previousAnger) {
            this.level = level;
            this.projectileId = projectileId;
            this.playerId = playerId;
            this.gameTime = gameTime;
            this.previousRecentProjectileTicks = previousRecentProjectileTicks;
            this.previousAnger = previousAnger;
        }

        private ServerLevel level() {
            return level;
        }

        private UUID projectileId() {
            return projectileId;
        }

        private UUID playerId() {
            return playerId;
        }

        private long gameTime() {
            return gameTime;
        }

        private long previousRecentProjectileTicks() {
            return previousRecentProjectileTicks;
        }

        private int previousAnger() {
            return previousAnger;
        }

        private boolean wasScheduled() {
            return scheduled;
        }

        private void markScheduled() {
            scheduled = true;
        }
    }
}
