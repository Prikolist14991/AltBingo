package com.zou.altbingo.events;

import com.zou.altbingo.bingo.BingoCardType;
import com.zou.altbingo.network.BingoGameService;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;

public final class MobKillHandler {
    private MobKillHandler() {
    }

    public static void onLivingDeath(LivingEntity entity, DamageSource source) {
        if (!(entity.level() instanceof net.minecraft.server.level.ServerLevel level)) {
            return;
        }

        var attacker = source.getEntity();
        if (attacker instanceof Projectile projectile) {
            attacker = projectile.getOwner();
        }
        if (!(attacker instanceof ServerPlayer player)) {
            return;
        }

        ResourceLocation target = level.registryAccess().registryOrThrow(Registries.ENTITY_TYPE)
                .getKey(entity.getType());
        if (target != null) {
            BingoGameService.completeMatchingCards(player, BingoCardType.MOB_KILL, target);
        }
    }
}
