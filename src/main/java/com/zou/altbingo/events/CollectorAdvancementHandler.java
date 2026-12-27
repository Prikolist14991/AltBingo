package com.zou.altbingo.events;

import com.zou.altbingo.data.PersistentEntityData;

import com.zou.altbingo.AltBingo;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Collector theme advancements that vanilla triggers cannot express:
 * planting every flower, applying five armor trim templates and collecting honey products.
 *
 * Progress is tracked per board (boardsCompleted + themeId + board items) so that it resets
 * between bingo boards, the same way ThemeAdvancementHandler does for item frames.
 */
public final class CollectorAdvancementHandler {
    private static final ResourceLocation FLOWERS_ACHIEVEMENT =
            new ResourceLocation(AltBingo.MOD_ID, "flowers_everywhere");
    private static final String FLOWERS_CRITERION = "plant_every_flower";

    private static final ResourceLocation TRIMS_ACHIEVEMENT =
            new ResourceLocation(AltBingo.MOD_ID, "nice_trim");
    private static final String TRIMS_CRITERION = "apply_five_trim_templates";

    private static final ResourceLocation HONEY_ACHIEVEMENT =
            new ResourceLocation(AltBingo.MOD_ID, "i_love_honey");
    private static final String HONEY_CRITERION = "collect_honey_products";

    private static final String TAG_FLOWERS = "altbingo_collector_flowers";
    private static final String TAG_TRIMS = "altbingo_collector_trims";
    private static final String TAG_HONEY = "altbingo_collector_honey";
    private static final String TAG_BOARD = "altbingo_collector_board";

    private static final int REQUIRED_TRIMS = 5;

    // Vanilla tags: modpacks may extend them, so the requirement follows the tag contents.
    private static final TagKey<Block> FLOWER_BLOCKS =
            TagKey.create(Registries.BLOCK, new ResourceLocation("minecraft", "small_flowers"));
    private static final TagKey<Block> TALL_FLOWER_BLOCKS =
            TagKey.create(Registries.BLOCK, new ResourceLocation("minecraft", "tall_flowers"));
    private static final TagKey<Item> TRIM_TEMPLATES =
            TagKey.create(Registries.ITEM, new ResourceLocation("minecraft", "trim_templates"));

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
            playerData.put(TAG_TRIMS, new ListTag());
            playerData.put(TAG_HONEY, new ListTag());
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

    public static void onItemAcquired(ServerPlayer player, ItemStack stack) {
        recordHoney(player, stack);
    }

    public static void onTrimApplied(ServerPlayer player, ItemStack template) {
        recordTrim(player, template);
    }

    private static void recordTrim(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty() || !stack.is(TRIM_TEMPLATES)) {
            return;
        }
        CompoundTag playerData = PersistentEntityData.get(player);
        String boardKey = boardKey(player);
        if (!boardKey.equals(playerData.getString(TAG_BOARD))) {
            playerData.putString(TAG_BOARD, boardKey);
            playerData.put(TAG_FLOWERS, new ListTag());
            playerData.put(TAG_TRIMS, new ListTag());
            playerData.put(TAG_HONEY, new ListTag());
        }

        ListTag trims = playerData.getList(TAG_TRIMS, Tag.TAG_STRING);
        String trimId = player.server.registryAccess()
                .registryOrThrow(Registries.ITEM).getKey(stack.getItem()).toString();
        if (contains(trims, trimId)) {
            return;
        }
        trims.add(StringTag.valueOf(trimId));
        playerData.put(TAG_TRIMS, trims);

        int required = trimTemplateCount(player.server);
        if (required > 0 && trims.size() >= Math.min(REQUIRED_TRIMS, required)) {
            award(player, TRIMS_ACHIEVEMENT, TRIMS_CRITERION);
        }
    }

    private static void recordHoney(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        Item item = stack.getItem();
        if (item != Items.HONEY_BOTTLE && item != Items.HONEY_BLOCK
                && item != Items.BEEHIVE && item != Items.HONEYCOMB) {
            return;
        }
        CompoundTag playerData = PersistentEntityData.get(player);
        String boardKey = boardKey(player);
        if (!boardKey.equals(playerData.getString(TAG_BOARD))) {
            playerData.putString(TAG_BOARD, boardKey);
            playerData.put(TAG_FLOWERS, new ListTag());
            playerData.put(TAG_TRIMS, new ListTag());
            playerData.put(TAG_HONEY, new ListTag());
        }

        ListTag honey = playerData.getList(TAG_HONEY, Tag.TAG_STRING);
        String itemId = player.server.registryAccess()
                .registryOrThrow(Registries.ITEM).getKey(item).toString();
        if (contains(honey, itemId)) {
            return;
        }
        honey.add(StringTag.valueOf(itemId));
        playerData.put(TAG_HONEY, honey);

        if (honey.size() >= 4) {
            award(player, HONEY_ACHIEVEMENT, HONEY_CRITERION);
        }
    }

    private static boolean isFlower(BlockState state) {
        return state.is(FLOWER_BLOCKS) || state.is(TALL_FLOWER_BLOCKS);
    }

    private static int flowerCount(ServerLevel level) {
        HolderLookup.RegistryLookup<Block> blocks =
                level.registryAccess().lookupOrThrow(Registries.BLOCK);
        return tagSize(blocks, FLOWER_BLOCKS) + tagSize(blocks, TALL_FLOWER_BLOCKS);
    }

    private static int trimTemplateCount(MinecraftServer server) {
        return tagSize(server.registryAccess().lookupOrThrow(Registries.ITEM), TRIM_TEMPLATES);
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
        Advancement advancement = player.getServer().getAdvancements().getAdvancement(advancementId);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", advancementId);
            return;
        }
        player.getAdvancements().award(advancement, criterion);
    }
}
