package com.zou.altbingo.events;

import com.zou.altbingo.data.PersistentEntityData;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.data.SpecialAdvancementData;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;

public final class SpecialAdvancementHandler {
    private static final String EQUAL_DUEL = "altbingo:equal_duel";
    private static final String EQUAL_DUEL_CRITERION = "kill_iron_armored_zombie";
    private static final String WTH_U_DOING = "altbingo:wth_u_doing";
    private static final String WTH_U_DOING_CRITERION = "respawn_dragon_and_summon_wither";
    private static final String MELOMAN = "altbingo:meloman";
    private static final String MELOMAN_CRITERION = "pick_up_skeleton_dropped_disc";
    private static final String PUMPKINTEAM = "altbingo:pumpkinteam";
    private static final String PUMPKINTEAM_CRITERION = "wither_with_golems_while_wearing_pumpkin";
    private static final String DISC_DROP_TAG = "altbingo_skeleton_creeper_disc";
    private static final String WITHER_IRON_GOLEM_TAG = "altbingo_nearby_iron_golem";
    private static final String WITHER_SNOW_GOLEM_TAG = "altbingo_nearby_snow_golem";
    private static final double GOLEM_RADIUS = 16.0;
    private static final double PLAYER_RADIUS = 16.0;
    private static final double END_MAIN_ISLAND_RADIUS = 150.0;
    private static final ThreadLocal<LivingEntity> CURRENT_LOOT_ENTITY = new ThreadLocal<>();

    private SpecialAdvancementHandler() {
    }

    public static void beginLoot(LivingEntity entity, DamageSource source) {
        if (entity instanceof Creeper
                && source.getEntity() instanceof Skeleton
                && source.getDirectEntity() instanceof AbstractArrow) {
            CURRENT_LOOT_ENTITY.set(entity);
        }
    }

    public static void endLoot() {
        CURRENT_LOOT_ENTITY.remove();
    }

    public static void onItemEntitySpawn(ItemEntity item) {
        LivingEntity source = CURRENT_LOOT_ENTITY.get();
        if (source instanceof Creeper && item.getItem().is(ItemTags.CREEPER_DROP_MUSIC_DISCS)) {
            PersistentEntityData.get(item).putBoolean(DISC_DROP_TAG, true);
        }
    }

    public static void onLivingDeath(LivingEntity entity, DamageSource source) {
        if (entity.level().isClientSide) {
            return;
        }

        if (entity instanceof Zombie zombie && hasFullIronArmor(zombie)) {
            ServerPlayer killer = getPlayerKiller(source);
            if (killer != null) {
                award(killer, EQUAL_DUEL, EQUAL_DUEL_CRITERION);
            }
        }

        if (entity instanceof EnderDragon && entity.level().dimension().equals(Level.END)) {
            SpecialAdvancementData data = SpecialAdvancementData.get(entity.level().getServer());
            data.markDragonKilledInEnd();
        }

        if (entity instanceof WitherBoss wither) {
            onWitherDeath(wither);
        }
    }

    public static void onLivingDrops(LivingEntity entity, DamageSource source, Collection<ItemEntity> drops) {
        if (!(entity instanceof Creeper)
                || !(source.getEntity() instanceof Skeleton)
                || !(source.getDirectEntity() instanceof AbstractArrow)) {
            return;
        }

        for (ItemEntity drop : drops) {
            if (drop.getItem().is(ItemTags.CREEPER_DROP_MUSIC_DISCS)) {
                PersistentEntityData.get(drop).putBoolean(DISC_DROP_TAG, true);
            }
        }
    }

    public static void onItemPickup(ServerPlayer player, ItemEntity item, ItemStack stack) {
        if (PersistentEntityData.get(item).getBoolean(DISC_DROP_TAG)
                && stack.is(ItemTags.CREEPER_DROP_MUSIC_DISCS)) {
            PersistentEntityData.get(item).remove(DISC_DROP_TAG);
            award(player, MELOMAN, MELOMAN_CRITERION);
        }
    }

    public static void onEntityJoinLevel(Entity entity, ServerLevel level) {
        if (entity instanceof EnderDragon && level.dimension().equals(Level.END)) {
            SpecialAdvancementData data = SpecialAdvancementData.get(level.getServer());
            if (data.markDragonRespawnedInEnd()) {
                awardWthToMainIslandPlayers(level);
            }
        } else if (entity instanceof WitherBoss && level.dimension().equals(Level.END)) {
            SpecialAdvancementData data = SpecialAdvancementData.get(level.getServer());
            if (data.markWitherSummonedInEnd()) {
                awardWthToMainIslandPlayers(level);
            }
        }

        if (entity instanceof WitherBoss wither) {
            markNearbyGolems(wither, level);
        } else if (entity instanceof IronGolem || entity instanceof SnowGolem) {
            for (WitherBoss wither : level.getEntitiesOfClass(
                    WitherBoss.class, entity.getBoundingBox().inflate(GOLEM_RADIUS))) {
                markGolem(wither, entity);
            }
        }
    }

    private static void markNearbyGolems(WitherBoss wither, ServerLevel level) {
        for (IronGolem golem : level.getEntitiesOfClass(
                IronGolem.class, wither.getBoundingBox().inflate(GOLEM_RADIUS))) {
            markGolem(wither, golem);
        }
        for (SnowGolem golem : level.getEntitiesOfClass(
                SnowGolem.class, wither.getBoundingBox().inflate(GOLEM_RADIUS))) {
            markGolem(wither, golem);
        }
    }

    private static void markGolem(WitherBoss wither, Entity golem) {
        if (golem instanceof IronGolem) {
            PersistentEntityData.get(wither).putBoolean(WITHER_IRON_GOLEM_TAG, true);
        } else if (golem instanceof SnowGolem) {
            PersistentEntityData.get(wither).putBoolean(WITHER_SNOW_GOLEM_TAG, true);
        }
    }

    private static void onWitherDeath(WitherBoss wither) {
        if (!PersistentEntityData.get(wither).getBoolean(WITHER_IRON_GOLEM_TAG)
                || !PersistentEntityData.get(wither).getBoolean(WITHER_SNOW_GOLEM_TAG)
                || !(wither.level() instanceof ServerLevel level)) {
            return;
        }

        double radiusSquared = PLAYER_RADIUS * PLAYER_RADIUS;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(wither) <= radiusSquared
                    && player.getItemBySlot(EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN)) {
                award(player, PUMPKINTEAM, PUMPKINTEAM_CRITERION);
            }
        }
    }

    private static boolean hasFullIronArmor(Zombie zombie) {
        return zombie.getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET)
                && zombie.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE)
                && zombie.getItemBySlot(EquipmentSlot.LEGS).is(Items.IRON_LEGGINGS)
                && zombie.getItemBySlot(EquipmentSlot.FEET).is(Items.IRON_BOOTS);
    }

    private static ServerPlayer getPlayerKiller(DamageSource source) {
        Entity attacker = source.getEntity();
        if (attacker instanceof Projectile projectile) {
            attacker = projectile.getOwner();
        }
        return attacker instanceof ServerPlayer player ? player : null;
    }

    private static void awardWthToMainIslandPlayers(ServerLevel endLevel) {
        if (!SpecialAdvancementData.get(endLevel.getServer()).hasBothBossesInEnd()) {
            return;
        }
        double radiusSquared = END_MAIN_ISLAND_RADIUS * END_MAIN_ISLAND_RADIUS;
        for (ServerPlayer player : endLevel.players()) {
            double x = player.getX();
            double z = player.getZ();
            if (x * x + z * z <= radiusSquared) {
                award(player, WTH_U_DOING, WTH_U_DOING_CRITERION);
            }
        }
    }

    private static void award(ServerPlayer player, String advancementId, String criterion) {
        ResourceLocation id = ResourceLocation.parse(advancementId);
        AdvancementHolder advancement = player.getServer().getAdvancements().get(id);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", id);
            return;
        }
        player.getAdvancements().award(advancement, criterion);
    }
}
