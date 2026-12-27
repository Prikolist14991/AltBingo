package com.zou.altbingo.events;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.bingo.BingoCardType;
import com.zou.altbingo.network.BingoGameService;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AltBingo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobKillHandler {
    private MobKillHandler() {
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }

        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof Projectile projectile) {
            attacker = projectile.getOwner();
        }
        if (!(attacker instanceof ServerPlayer player)) {
            return;
        }

        ResourceLocation target = player.serverLevel().registryAccess().registryOrThrow(Registries.ENTITY_TYPE)
                .getKey(event.getEntity().getType());
        BingoGameService.completeMatchingCards(player, BingoCardType.MOB_KILL, target);
    }
}
