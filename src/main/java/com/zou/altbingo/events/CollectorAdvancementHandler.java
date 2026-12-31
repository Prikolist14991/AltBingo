package com.zou.altbingo.events;

import com.zou.altbingo.data.PersistentEntityData;

import com.zou.altbingo.AltBingo;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class CollectorAdvancementHandler {
    private static final ResourceLocation FLOWERS_ACHIEVEMENT =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, "flowers_everywhere");
    private static final String FLOWERS_CRITERION = "plant_every_flower";

    private static final ResourceLocation TRIMS_ACHIEVEMENT =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, "nice_trim");
    private static final String TRIMS_CRITERION = "apply_five_trim_templates";

    private static final ResourceLocation HONEY_ACHIEVEMENT =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, "i_love_honey");
    private static final String HONEY_CRITERION = "collect_honey_products";

    private static final String TAG_FLOWERS = "altbingo_collector_flowers";
    private static final String TAG_APPLIED_TRIMS = "altbingo_collector_applied_trims";
    private static final String TAG_BOARD = "altbingo_collector_board";

    private static final int REQUIRED_APPLIED_TRIMS = 4;

    private static final TagKey<Block> FLOWER_BLOCKS =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("minecraft", "small_flowers"));
    private static final TagKey<Block> TALL_FLOWER_BLOCKS =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("minecraft", "tall_flowers"));
    private CollectorAdvancementHandler() {
    }

    public static void onBlockPlaced(ServerLevel level, ServerPlayer player, BlockState state) {
        if (!isFlower(state)) {
            return;
        }

        String flowerId = level.registryAccess()
                .registryOrThrow(Registries.BLOCK).getKey(state.getBlock()).toString();
        String boardKey = boardKey(player);
        CompoundTag playerData = PersistentEntityData.get(player);
        if (!boardKey.equals(playerData.getString(TAG_BOARD))) {
            playerData.putString(TAG_BOARD, boardKey);
            playerData.put(TAG_FLOWERS, new ListTag());
            playerData.put(TAG_APPLIED_TRIMS, new ListTag());
        }

        ListTag planted = playerData.getList(TAG_FLOWERS, Tag.TAG_STRING);
        if (contains(planted, flowerId)) {
            return;
        }
        planted.add(StringTag.valueOf(flowerId));
        playerData.put(TAG_FLOWERS, planted);

        int required = flowerCount(level);
        if (required > 0 && planted.size() >= required) {
            award(player, FLOWERS_ACHIEVEMENT, FLOWERS_CRITERION);
        }
    }

    public static void checkHoneyInventory(ServerPlayer player) {
        if (hasItem(player, Items.HONEY_BOTTLE)
                && hasItem(player, Items.BEEHIVE)
                && hasItem(player, Items.HONEYCOMB)) {
            award(player, HONEY_ACHIEVEMENT, HONEY_CRITERION);
        }
    }

    public static void onTrimApplied(ServerPlayer player, ItemStack result) {
        var trim = result.get(DataComponents.TRIM);
        if (trim == null) {
            return;
        }

        CompoundTag playerData = PersistentEntityData.get(player);
        String boardKey = boardKey(player);
        if (!boardKey.equals(playerData.getString(TAG_BOARD))) {
            playerData.putString(TAG_BOARD, boardKey);
            playerData.put(TAG_FLOWERS, new ListTag());
            playerData.put(TAG_APPLIED_TRIMS, new ListTag());
        }

        String trimId = trim.pattern().unwrapKey()
                .map(key -> key.location().toString())
                .orElse(null);
        if (trimId == null) {
            return;
        }
        ListTag appliedTrims = playerData.getList(TAG_APPLIED_TRIMS, Tag.TAG_STRING);
        if (contains(appliedTrims, trimId)) {
            return;
        }
        appliedTrims.add(StringTag.valueOf(trimId));
        playerData.put(TAG_APPLIED_TRIMS, appliedTrims);
        if (appliedTrims.size() >= REQUIRED_APPLIED_TRIMS) {
            award(player, TRIMS_ACHIEVEMENT, TRIMS_CRITERION);
        }
    }

    private static boolean hasItem(ServerPlayer player, Item item) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (player.getInventory().getItem(slot).is(item)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isFlower(BlockState state) {
        return state.is(FLOWER_BLOCKS) || state.is(TALL_FLOWER_BLOCKS);
    }

    private static int flowerCount(ServerLevel level) {
        HolderLookup.RegistryLookup<Block> blocks =
                level.registryAccess().lookupOrThrow(Registries.BLOCK);
        return tagSize(blocks, FLOWER_BLOCKS) + tagSize(blocks, TALL_FLOWER_BLOCKS);
    }

    private static <T> int tagSize(HolderLookup.RegistryLookup<T> lookup, TagKey<T> tag) {
        return lookup.get(tag).map(set -> set.size()).orElse(0);
    }

    private static String boardKey(ServerPlayer player) {
        com.zou.altbingo.data.BingoSavedData bingo = com.zou.altbingo.data.BingoSavedData.get(player);
        if (bingo.board() == null || !bingo.isInitialized() || bingo.isGameComplete()) {
            return "";
        }
        return bingo.boardsCompleted() + ":" + bingo.themeId();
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
}
