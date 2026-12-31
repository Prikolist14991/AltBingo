package com.zou.altbingo.events;

import com.zou.altbingo.bingo.BingoCardType;
import com.zou.altbingo.network.BingoGameService;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ContainerItemAcquisitionHandler {
    private static final Map<UUID, Map<ResourceLocation, Integer>> LAST_ITEM_COUNTS = new HashMap<>();
    private static final Set<UUID> DIRTY_PLAYERS = new HashSet<>();

    private ContainerItemAcquisitionHandler() {
    }

    public static void onPlayerLogin(ServerPlayer player) {
        LAST_ITEM_COUNTS.put(player.getUUID(), countItems(player));
        DIRTY_PLAYERS.remove(player.getUUID());
        CollectorAdvancementHandler.checkHoneyInventory(player);
        TechAdvancementHandler.checkTechFarmerInventory(player);
    }

    public static void onInventoryChanged(ServerPlayer player) {
        DIRTY_PLAYERS.add(player.getUUID());
    }

    public static void onPlayerTick(ServerPlayer player) {
        UUID playerId = player.getUUID();
        if (!DIRTY_PLAYERS.remove(playerId)) {
            return;
        }

        Map<ResourceLocation, Integer> currentCounts = countItems(player);
        Map<ResourceLocation, Integer> previousCounts = LAST_ITEM_COUNTS.put(playerId, currentCounts);
        if (previousCounts == null) {
            CollectorAdvancementHandler.checkHoneyInventory(player);
            TechAdvancementHandler.checkTechFarmerInventory(player);
            return;
        }

        for (Map.Entry<ResourceLocation, Integer> entry : currentCounts.entrySet()) {
            if (entry.getValue() > previousCounts.getOrDefault(entry.getKey(), 0)) {
                BingoGameService.completeMatchingCards(player, BingoCardType.ITEM, entry.getKey());
            }
        }
        CollectorAdvancementHandler.checkHoneyInventory(player);
        TechAdvancementHandler.checkTechFarmerInventory(player);
    }

    public static void onPlayerLogout(ServerPlayer player) {
        UUID playerId = player.getUUID();
        LAST_ITEM_COUNTS.remove(playerId);
        DIRTY_PLAYERS.remove(playerId);
    }

    private static Map<ResourceLocation, Integer> countItems(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        Registry<Item> items = player.serverLevel().registryAccess().registryOrThrow(Registries.ITEM);
        Map<ResourceLocation, Integer> counts = new HashMap<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty()) {
                ResourceLocation id = items.getKey(stack.getItem());
                if (id != null) {
                    counts.merge(id, stack.getCount(), Integer::sum);
                }
            }
        }
        return counts;
    }
}
