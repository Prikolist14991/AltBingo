package com.zou.altbingo.events;

import com.zou.altbingo.network.BingoGameService;
import com.zou.altbingo.data.BingoSavedData;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

public final class BingoEventHandlers {
    private BingoEventHandlers() {
    }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            MobKillHandler.onLivingDeath(entity, source);
            TechAdvancementHandler.onLivingDeath(entity, source);
            SpecialAdvancementHandler.onLivingDeath(entity, source);
            ReflectedArrowAdvancementHandler.onLivingDeath(entity, source);
        });
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            TechAdvancementHandler.onEntityJoinLevel(entity, world);
            ExplorerAdvancementHandler.onEntityJoinLevel(entity, world);
            SpecialAdvancementHandler.onEntityJoinLevel(entity, world);
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.player;
            ContainerItemAcquisitionHandler.onPlayerLogin(player);
            WorldLoadHandler.onPlayerLogin(player);
            ExplorerAdvancementHandler.onPlayerLogin(player);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.player;
            BingoSavedData bingoData = BingoSavedData.get(player);
            if (bingoData.isInitialized()) {
                bingoData.saveNow(player);
            }
            TechAdvancementHandler.onPlayerLogout(player);
            ExplorerAdvancementHandler.onPlayerLogout(player);
            ThemeAdvancementHandler.onPlayerLogout(player);
            ContainerItemAcquisitionHandler.onPlayerLogout(player);
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            WorldLoadHandler.onDimensionChange(player);
            ExplorerAdvancementHandler.onDimensionChange(player, destination.dimension());
        });
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (ServerPlayer player : world.players()) {
                ContainerItemAcquisitionHandler.onPlayerTick(player);
                TechAdvancementHandler.onPlayerTick(player);
                ExplorerAdvancementHandler.onPlayerTick(player);
                ThemeAdvancementHandler.onPlayerTick(player);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            WardenProjectileDistractionAdvancementHandler.onServerTick();
            WaterPotionExtinguishAdvancementHandler.onServerTick(server);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            WardenProjectileDistractionAdvancementHandler.onServerStopped();
            WaterPotionExtinguishAdvancementHandler.onServerStopped();
        });
        EntitySleepEvents.START_SLEEPING.register((entity, position) -> {
            if (entity instanceof ServerPlayer player) {
                ThemeAdvancementHandler.onPlayerSleepInBed(player, position);
            }
        });
        EntitySleepEvents.STOP_SLEEPING.register((entity, position) -> {
            if (entity instanceof ServerPlayer player) {
                ThemeAdvancementHandler.onPlayerWakeUp(player);
            }
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (player instanceof ServerPlayer serverPlayer) {
                ThemeAdvancementHandler.onItemFrameInteract(serverPlayer, hand, entity);
            }
            return InteractionResult.PASS;
        });
    }
}
