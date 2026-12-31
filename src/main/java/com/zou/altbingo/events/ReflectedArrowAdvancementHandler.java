package com.zou.altbingo.events;

import com.zou.altbingo.data.PersistentEntityData;

import com.zou.altbingo.AltBingo;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;

import java.util.UUID;

public final class ReflectedArrowAdvancementHandler {
    private static final String REFLECTED_BY_TAG = "altbingo_reflected_by";
    private static final ResourceLocation ADVANCEMENT_ID =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, "dnt_shoot");
    private static final String CRITERION = "reflected_arrow_kill";

    private ReflectedArrowAdvancementHandler() {
    }

    public static void onShieldBlock(ServerPlayer player, DamageSource source) {
        if (!(source.getDirectEntity() instanceof AbstractArrow arrow)) {
            return;
        }

        PersistentEntityData.get(arrow).putUUID(REFLECTED_BY_TAG, player.getUUID());
    }

    public static void onLivingDeath(LivingEntity entity, DamageSource source) {
        if (entity.level().isClientSide || entity instanceof Player) {
            return;
        }
        if (!(source.getDirectEntity() instanceof AbstractArrow arrow)
                || !PersistentEntityData.get(arrow).hasUUID(REFLECTED_BY_TAG)) {
            return;
        }

        UUID reflectorId = PersistentEntityData.get(arrow).getUUID(REFLECTED_BY_TAG);
        ServerPlayer reflector = entity.level().getServer().getPlayerList().getPlayer(reflectorId);
        if (reflector == null) {
            return;
        }

        AdvancementHolder advancement = reflector.getServer().getAdvancements().get(ADVANCEMENT_ID);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", ADVANCEMENT_ID);
            return;
        }

        PersistentEntityData.get(arrow).remove(REFLECTED_BY_TAG);
        reflector.getAdvancements().award(advancement, CRITERION);
    }
}
