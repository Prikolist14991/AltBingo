package com.zou.altbingo.events;

import com.zou.altbingo.bingo.BingoCardType;
import com.zou.altbingo.network.BingoGameService;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class ItemPickupHandler {
    private ItemPickupHandler() {
    }

    public static void onItemAcquired(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        var itemId = player.serverLevel().registryAccess()
                .registryOrThrow(Registries.ITEM).getKey(stack.getItem());
        if (itemId != null) {
            BingoGameService.completeMatchingCards(player, BingoCardType.ITEM, itemId);
        }
    }
}
