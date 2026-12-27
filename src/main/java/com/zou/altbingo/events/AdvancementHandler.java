package com.zou.altbingo.events;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.bingo.BingoCardType;
import com.zou.altbingo.network.BingoGameService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AltBingo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AdvancementHandler {
    private AdvancementHandler() {
    }

    @SubscribeEvent
    public static void onAdvancementEarn(AdvancementEvent.AdvancementEarnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BingoGameService.completeMatchingCards(player, BingoCardType.ADVANCEMENT,
                    event.getAdvancement().getId());
        }
    }
}
