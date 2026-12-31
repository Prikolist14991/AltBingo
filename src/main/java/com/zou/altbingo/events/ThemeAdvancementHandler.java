package com.zou.altbingo.events;

import com.zou.altbingo.data.PersistentEntityData;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.bingo.BingoCardType;
import com.zou.altbingo.data.BingoSavedData;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionHand;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ThemeAdvancementHandler {
    private static final ResourceLocation COLLECTOR_ACHIEVEMENT =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, "collector_showcase");
    private static final ResourceLocation TECH_ACHIEVEMENT =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, "catapult");
    private static final ResourceLocation EXPLORER_ACHIEVEMENT =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, "long_journey");

    private static final String COLLECTOR_CRITERION = "place_three_bingo_items";
    private static final String TECH_CRITERION = "travel_from_bottom_to_top";
    private static final String EXPLORER_CRITERION = "sleep_in_three_biomes";

    private static final String TAG_FRAME_BOARD = "altbingo_collector_board";
    private static final String TAG_FRAME_ITEMS = "altbingo_collector_items";
    private static final String TAG_SLEEP_PENDING_BIOME = "altbingo_sleep_pending_biome";
    private static final String TAG_SLEEP_BIOMES = "altbingo_sleep_biomes";
    private static final long CATAPULT_TIME_LIMIT_TICKS = 200;
    private static final Map<UUID, Long> CATAPULT_START_TICKS = new HashMap<>();
    private static final Set<UUID> CATAPULT_LOWEST_CONTACT = new HashSet<>();
    private static final Map<UUID, List<PendingFramePlacement>> PENDING_FRAME_PLACEMENTS = new HashMap<>();

    private ThemeAdvancementHandler() {
    }

    public static void onItemFrameInteract(ServerPlayer player, InteractionHand hand, Entity target) {
        if (!(target instanceof ItemFrame frame)
                || !frame.getItem().isEmpty()) {
            return;
        }

        var heldStack = player.getItemInHand(hand);
        if (heldStack.isEmpty()) {
            return;
        }

        BingoSavedData bingo = BingoSavedData.get(player);
        if (bingo.board() == null || !bingo.isInitialized() || bingo.isGameComplete()) {
            return;
        }

        ResourceLocation itemId = player.serverLevel().registryAccess()
                .registryOrThrow(Registries.ITEM).getKey(heldStack.getItem());
        if (itemId == null || bingo.board().cards().stream().noneMatch(card ->
                card.type() == BingoCardType.ITEM && card.target().equals(itemId))) {
            return;
        }

        PENDING_FRAME_PLACEMENTS.computeIfAbsent(player.getUUID(), ignored -> new ArrayList<>())
                .add(new PendingFramePlacement(frame.getUUID(), itemId));
    }

    public static void onPlayerSleepInBed(ServerPlayer player, net.minecraft.core.BlockPos position) {
        player.serverLevel().getBiome(position).unwrapKey()
                .ifPresent(key -> PersistentEntityData.get(player)
                        .putString(TAG_SLEEP_PENDING_BIOME, key.location().toString()));
    }

    public static void onPlayerWakeUp(ServerPlayer player) {
        CompoundTag playerData = PersistentEntityData.get(player);
        String biomeId = playerData.getString(TAG_SLEEP_PENDING_BIOME);
        if (biomeId.isEmpty()) {
            return;
        }
        playerData.remove(TAG_SLEEP_PENDING_BIOME);

        ListTag biomes = playerData.getList(TAG_SLEEP_BIOMES, Tag.TAG_STRING);
        if (contains(biomes, biomeId)) {
            return;
        }
        biomes.add(StringTag.valueOf(biomeId));
        playerData.put(TAG_SLEEP_BIOMES, biomes);
        if (biomes.size() >= 3) {
            award(player, EXPLORER_ACHIEVEMENT, EXPLORER_CRITERION);
        }
    }

    public static void onPlayerTick(ServerPlayer player) {
        processFramePlacements(player);
        processCatapultAttempt(player);
    }

    public static void onPlayerLogout(ServerPlayer player) {
        CATAPULT_START_TICKS.remove(player.getUUID());
        CATAPULT_LOWEST_CONTACT.remove(player.getUUID());
        PENDING_FRAME_PLACEMENTS.remove(player.getUUID());
    }

    private static void processFramePlacements(ServerPlayer player) {
        List<PendingFramePlacement> pending = PENDING_FRAME_PLACEMENTS.remove(player.getUUID());
        if (pending == null || pending.isEmpty()) {
            return;
        }

        for (PendingFramePlacement placement : pending) {
            Entity entity = player.serverLevel().getEntity(placement.frameId());
            if (!(entity instanceof ItemFrame frame) || frame.getItem().isEmpty()) {
                continue;
            }
            ResourceLocation placedItemId = player.serverLevel().registryAccess()
                    .registryOrThrow(Registries.ITEM).getKey(frame.getItem().getItem());
            if (!placement.itemId().equals(placedItemId)) {
                continue;
            }
            recordPlacedBoardItem(player, placement.itemId());
        }
    }

    private static void recordPlacedBoardItem(ServerPlayer player, ResourceLocation itemId) {
        BingoSavedData bingo = BingoSavedData.get(player);
        if (bingo.board() == null || !bingo.isInitialized() || bingo.isGameComplete()) {
            return;
        }

        List<String> boardItems = bingo.board().cards().stream()
                .filter(card -> card.type() == BingoCardType.ITEM)
                .map(card -> card.target().toString())
                .sorted(Comparator.naturalOrder())
                .toList();
        if (!boardItems.contains(itemId.toString())) {
            return;
        }

        String boardKey = bingo.boardsCompleted() + ":" + bingo.themeId() + ":"
                + String.join(",", boardItems);
        CompoundTag playerData = PersistentEntityData.get(player);
        if (!boardKey.equals(playerData.getString(TAG_FRAME_BOARD))) {
            playerData.putString(TAG_FRAME_BOARD, boardKey);
            playerData.put(TAG_FRAME_ITEMS, new ListTag());
        }

        ListTag placedItems = playerData.getList(TAG_FRAME_ITEMS, Tag.TAG_STRING);
        if (contains(placedItems, itemId.toString())) {
            return;
        }
        placedItems.add(StringTag.valueOf(itemId.toString()));
        playerData.put(TAG_FRAME_ITEMS, placedItems);
        if (placedItems.size() >= 3) {
            award(player, COLLECTOR_ACHIEVEMENT, COLLECTOR_CRITERION);
        }
    }

    private static void processCatapultAttempt(ServerPlayer player) {
        if (!player.level().dimension().equals(Level.OVERWORLD)) {
            CATAPULT_START_TICKS.remove(player.getUUID());
            return;
        }

        long gameTime = player.serverLevel().getGameTime();
        long lowestY = -60L;
        long highestY = player.serverLevel().getMaxBuildHeight() - 1L;
        UUID playerId = player.getUUID();

        boolean atLowestPoint = player.getY() <= lowestY;
        if (atLowestPoint && CATAPULT_LOWEST_CONTACT.add(playerId)) {
            CATAPULT_START_TICKS.putIfAbsent(playerId, gameTime);
        } else if (!atLowestPoint) {
            CATAPULT_LOWEST_CONTACT.remove(playerId);
        }

        Long startTime = CATAPULT_START_TICKS.get(playerId);
        if (startTime == null) {
            return;
        }

        long elapsed = gameTime - startTime;
        if (elapsed > CATAPULT_TIME_LIMIT_TICKS) {
            CATAPULT_START_TICKS.remove(playerId);
        } else if (player.getY() >= highestY) {
            CATAPULT_START_TICKS.remove(playerId);
            CATAPULT_LOWEST_CONTACT.remove(playerId);
            award(player, TECH_ACHIEVEMENT, TECH_CRITERION);
        }
    }

    private static boolean contains(ListTag values, String expected) {
        for (int i = 0; i < values.size(); i++) {
            if (values.getString(i).equals(expected)) {
                return true;
            }
        }
        return false;
    }

    private static void award(ServerPlayer player, ResourceLocation advancementId, String criterion) {
        AdvancementHolder advancement = player.getServer().getAdvancements().get(advancementId);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", advancementId);
            return;
        }
        player.getAdvancements().award(advancement, criterion);
    }

    private record PendingFramePlacement(UUID frameId, ResourceLocation itemId) {
    }
}
