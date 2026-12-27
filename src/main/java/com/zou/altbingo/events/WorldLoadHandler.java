package com.zou.altbingo.events;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.bingo.BingoProgression;
import com.zou.altbingo.data.BingoSavedData;
import com.zou.altbingo.network.BingoGameService;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AltBingo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WorldLoadHandler {
    private WorldLoadHandler() {
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BingoSavedData data = BingoSavedData.get(player);
            if (data.isInitialized()) {
                BingoGameService.sync(player);
            }
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BingoGameService.sync(player);
        }
    }

    @SubscribeEvent
    public static void onTravelToDimension(EntityTravelToDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        BingoSavedData data = BingoSavedData.get(player);
        if (!data.isInitialized()
                || BingoProgression.canAccessDimension(data.config(), data.boardsCompleted(), event.getDimension())) {
            return;
        }

        event.setCanceled(true);
        String messageKey = event.getDimension().equals(Level.NETHER)
                ? "bingo.error.dimension.nether_locked"
                : "bingo.error.dimension.end_locked";
        int requiredBingos = BingoProgression.requiredBingos(data.config().bingoCount(), event.getDimension());
        player.displayClientMessage(Component.translatable(messageKey, requiredBingos), true);
    }
}
