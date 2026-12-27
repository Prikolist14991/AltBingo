package com.zou.altbingo.events;

import com.zou.altbingo.data.PersistentEntityData;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.data.SpecialAdvancementData;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;


public final class TechAdvancementHandler {
    private static final ResourceLocation EXPLOSIVE_REVENGE =
            new ResourceLocation(AltBingo.MOD_ID, "explosive_revenge");
    private static final String EXPLOSIVE_REVENGE_CRITERION = "kill_warden_with_tnt";

    private static final ResourceLocation TECH_FARMER =
            new ResourceLocation(AltBingo.MOD_ID, "tech_farmer");
    private static final String TECH_FARMER_CRITERION = "obtain_five_stacks_of_iron";

    private static final ResourceLocation FAST_ARROWS =
            new ResourceLocation(AltBingo.MOD_ID, "fast_arrows");
    private static final String FAST_ARROWS_CRITERION = "kill_respawned_dragon_quickly";

    private static final ResourceLocation NOTHING_THERE =
            new ResourceLocation(AltBingo.MOD_ID, "nothing_there");
    private static final String NOTHING_THERE_CRITERION = "reach_y_minus_84";

    private static final ResourceLocation POEHALI =
            new ResourceLocation(AltBingo.MOD_ID, "poehali");
    private static final String POEHALI_CRITERION = "travel_far_with_ender_pearl";

    private static final String TAG_IRON_COUNTER = "altbingo_tech_iron";

    private static final int IRON_REQUIRED = 5 * 64;
    private static final long DRAGON_WINDOW_TICKS = 20L * 20L;
    private static final double VOID_TARGET_Y = -84.0;
    private static final double WARDEN_TNT_RADIUS = 32.0;

    private static final long PEARL_WINDOW_TICKS = 10L * 20L;
    private static final double PEARL_DISTANCE = 5000.0;
    private static final double PEARL_JUMP_THRESHOLD = 64.0;

    private static final Map<ResourceKey<Level>, Long> DRAGON_SPAWN_TICKS = new HashMap<>();
    private static final Set<UUID> VOID_WARNED = new HashSet<>();
    private static final Map<UUID, PearlRun> PEARL_RUNS = new HashMap<>();

    private TechAdvancementHandler() {
    }

    public static void onLivingDeath(net.minecraft.world.entity.LivingEntity entity, DamageSource source) {
        if (entity.level().isClientSide) {
            return;
        }

        if (entity instanceof Warden warden) {
            onWardenDeath(warden, source);
        }

        if (entity instanceof EnderDragon dragon) {
            onDragonDeath(dragon, source);
        }
    }

    private static void onWardenDeath(Warden warden, DamageSource source) {
        if (!(warden.level() instanceof ServerLevel level)) {
            return;
        }
        if (!(source.getDirectEntity() instanceof PrimedTnt)) {
            return;
        }

        Player nearest = level.getNearestPlayer(warden, WARDEN_TNT_RADIUS);
        if (nearest instanceof ServerPlayer player) {
            award(player, EXPLOSIVE_REVENGE, EXPLOSIVE_REVENGE_CRITERION);
        }
    }

    private static void onDragonDeath(EnderDragon dragon, DamageSource source) {
        if (!(dragon.level() instanceof ServerLevel level) || !level.dimension().equals(Level.END)) {
            return;
        }
        ResourceKey<Level> dimension = level.dimension();
        Long spawnTick = DRAGON_SPAWN_TICKS.remove(dimension);
        if (spawnTick == null) {
            return;
        }
        if (level.getGameTime() - spawnTick > DRAGON_WINDOW_TICKS) {
            return;
        }

        ServerPlayer killer = playerFromSource(source);
        if (killer != null) {
            award(killer, FAST_ARROWS, FAST_ARROWS_CRITERION);
        }
    }

    public static void onEntityJoinLevel(Entity entity, ServerLevel level) {
        if (!(entity instanceof EnderDragon) || !level.dimension().equals(Level.END)) {
            return;
        }
        ResourceKey<Level> dimension = level.dimension();
        if (DRAGON_SPAWN_TICKS.containsKey(dimension)) {
            return;
        }
        if (SpecialAdvancementData.get(level.getServer()).hasDragonBeenKilled()) {
            DRAGON_SPAWN_TICKS.put(dimension, level.getGameTime());
        }
    }

    public static void onItemAcquired(ServerPlayer player, net.minecraft.world.item.ItemStack stack) {
        countIron(player, stack);
    }

    private static void countIron(ServerPlayer player, net.minecraft.world.item.ItemStack stack) {
        if (stack.isEmpty() || !stack.is(Items.IRON_INGOT)) {
            return;
        }
        int total = PersistentEntityData.get(player).getInt(TAG_IRON_COUNTER) + stack.getCount();
        PersistentEntityData.get(player).putInt(TAG_IRON_COUNTER, total);
        if (total >= IRON_REQUIRED) {
            award(player, TECH_FARMER, TECH_FARMER_CRITERION);
        }
    }

    public static void onPlayerTick(ServerPlayer player) {
        if (player.isSpectator()) {
            return;
        }
        if (player.getY() <= VOID_TARGET_Y && VOID_WARNED.add(player.getUUID())) {
            award(player, NOTHING_THERE, NOTHING_THERE_CRITERION);
        }
        trackPearlRun(player);
    }

    private static void trackPearlRun(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 current = player.position();
        UUID playerId = player.getUUID();
        PearlRun run = PEARL_RUNS.get(playerId);

        if (run == null) {
            Vec3 previous = LAST_POSITION.get(playerId);
            LAST_POSITION.put(playerId, current);
            if (previous != null && previous.distanceTo(current) >= PEARL_JUMP_THRESHOLD) {
                PEARL_RUNS.put(playerId, new PearlRun(level.getGameTime(), previous));
            }
            return;
        }

        if (level.getGameTime() - run.startTick() > PEARL_WINDOW_TICKS) {
            PEARL_RUNS.remove(playerId);
            return;
        }

        if (run.startPosition().distanceTo(current) >= PEARL_DISTANCE) {
            PEARL_RUNS.remove(playerId);
            award(player, POEHALI, POEHALI_CRITERION);
        }
    }

    private static final Map<UUID, Vec3> LAST_POSITION = new HashMap<>();

    public static void onPlayerLogout(ServerPlayer player) {
        UUID playerId = player.getUUID();
        VOID_WARNED.remove(playerId);
        PEARL_RUNS.remove(playerId);
        LAST_POSITION.remove(playerId);
    }

    private static ServerPlayer playerFromSource(DamageSource source) {
        Entity attacker = source.getEntity();
        if (attacker instanceof net.minecraft.world.entity.projectile.Projectile projectile) {
            attacker = projectile.getOwner();
        }
        return attacker instanceof ServerPlayer player ? player : null;
    }

    private static void award(ServerPlayer player, ResourceLocation advancementId, String criterion) {
        Advancement advancement = player.getServer().getAdvancements().getAdvancement(advancementId);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", advancementId);
            return;
        }
        player.getAdvancements().award(advancement, criterion);
    }

    private record PearlRun(long startTick, Vec3 startPosition) {
    }
}
