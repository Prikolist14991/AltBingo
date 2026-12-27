package com.zou.altbingo.events;

import com.zou.altbingo.bingo.BingoProgression;
import com.zou.altbingo.data.BingoSavedData;
import com.zou.altbingo.network.BingoGameService;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class WorldLoadHandler {
    private WorldLoadHandler() {
    }

    public static void onPlayerLogin(ServerPlayer player) {
        BingoSavedData data = BingoSavedData.get(player);
        if (data.isInitialized()) {
            BingoGameService.sync(player);
        }
    }

    public static void onDimensionChange(ServerPlayer player) {
        BingoGameService.sync(player);
    }

    public static boolean canTravelToDimension(ServerPlayer player, ResourceKey<Level> dimension) {
        BingoSavedData data = BingoSavedData.get(player);
        if (!data.isInitialized()
                || BingoProgression.canAccessDimension(data.config(), data.boardsCompleted(), dimension)) {
            return true;
        }

        String messageKey = dimension.equals(Level.NETHER)
                ? "bingo.error.dimension.nether_locked"
                : "bingo.error.dimension.end_locked";
        int requiredBingos = BingoProgression.requiredBingos(data.config().bingoCount(), dimension);
        player.displayClientMessage(Component.translatable(messageKey, requiredBingos), true);
        return false;
    }
}
