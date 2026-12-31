package com.zou.altbingo.events;

import com.zou.altbingo.bingo.BingoCardType;
import com.zou.altbingo.network.BingoGameService;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;

public final class AdvancementHandler {
    private AdvancementHandler() {
    }

    public static void onAdvancementEarn(ServerPlayer player, AdvancementHolder advancement) {
        BingoGameService.completeMatchingCards(player, BingoCardType.ADVANCEMENT,
                advancement.id());
    }
}
