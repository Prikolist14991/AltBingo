package com.zou.altbingo.network;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.bingo.BingoBoard;
import com.zou.altbingo.bingo.BingoCard;
import com.zou.altbingo.bingo.BingoCardType;
import com.zou.altbingo.bingo.theme.BingoTheme;
import com.zou.altbingo.data.BingoSavedData;
import com.zou.altbingo.rewards.RewardConfig;
import com.zou.altbingo.worldgen.BingoWorldConfig;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class BingoGameService {
    private BingoGameService() {
    }

    public static void onClientHello(ServerPlayer player, BingoWorldConfig requestedConfig) {
        BingoSavedData data = BingoSavedData.get(player);
        if (!data.isInitialized()) {
            try {
                RewardConfig rewards = RewardConfig.load(
                        requestedConfig.rewardFile(), BingoWorldConfig.clampCount(requestedConfig.bingoCount()),
                        player.serverLevel().registryAccess());
                data.initialize(requestedConfig, rewards);
                data.saveNow(player);
            } catch (IllegalArgumentException | IllegalStateException e) {
                AltBingo.LOGGER.error("[AltBingo] could not initialize bingo for player {}", player.getGameProfile().getName(), e);
                player.displayClientMessage(Component.translatable("bingo.error.reward_config",
                        requestedConfig.rewardFile()), false);
                return;
            }
        }
        sync(player);
    }

    public static void chooseTheme(ServerPlayer player, String themeId) {
        BingoSavedData data = BingoSavedData.get(player);
        BingoTheme theme = BingoTheme.byId(themeId);
        if (!data.isInitialized() || !data.isAwaitingTheme() || theme == null
                || data.hasPlayedTheme(themeId)) {
            player.displayClientMessage(Component.translatable("bingo.error.theme_unavailable"), true);
            sync(player);
            return;
        }

        try {
            data.startBoard(theme, player.serverLevel());
            data.saveNow(player);
        } catch (IllegalStateException e) {
            AltBingo.LOGGER.error("[AltBingo] could not generate bingo board for player {}",
                    player.getGameProfile().getName(), e);
            player.displayClientMessage(Component.translatable("bingo.error.board_generation"), false);
            sync(player);
            return;
        }
        sync(player);
    }

    public static void sync(ServerPlayer player) {
        BingoSavedData data = BingoSavedData.get(player);
        if (data.isInitialized()) {
            try {
                if (data.resumeBoardWithFirstTheme(player.serverLevel())) {
                    data.saveNow(player);
                }
            } catch (IllegalStateException e) {
                AltBingo.LOGGER.error("[AltBingo] could not restore the selected bingo theme for player {}",
                        player.getGameProfile().getName(), e);
                player.displayClientMessage(Component.translatable("bingo.error.theme_restore"), false);
            }
            try {
                if (data.repairDuplicateCards(player.serverLevel())) {
                    AltBingo.LOGGER.info("[AltBingo] repaired duplicate tasks for player {}",
                            player.getGameProfile().getName());
                    data.saveNow(player);
                }
            } catch (IllegalStateException e) {
                AltBingo.LOGGER.error("[AltBingo] could not repair duplicate tasks for player {}",
                        player.getGameProfile().getName(), e);
                player.displayClientMessage(Component.translatable("bingo.error.duplicate_tasks"), false);
            }
            BingoPayloads.sendState(player, data.toSyncTag());
        }
    }

    public static void completeMatchingCards(ServerPlayer player, BingoCardType type, ResourceLocation target) {
        BingoSavedData data = BingoSavedData.get(player);
        BingoBoard board = data.board();
        if (!data.isInitialized() || board == null || data.isGameComplete()) {
            return;
        }

        boolean changed = false;
        for (BingoCard card : board.cards()) {
            if (card.type() == type && card.target().equals(target)
                    && rewardCard(player, data, card, true)) {
                changed = true;
            }
        }
        if (!changed) {
            return;
        }

        for (int line : board.completedUnrewardedLines()) {
            board.markLineRewarded(line);
            rewardLine(player, data);
        }

        if (board.isFullyComplete()) {
            data.finishBoard(player.serverLevel());
            player.displayClientMessage(Component.translatable("bingo.msg.bingo_complete"), false);
            if (data.config().bingoCount() == 1) {
                player.displayClientMessage(Component.translatable("bingo.msg.dimension.end_unlocked"), false);
            } else if (data.boardsCompleted() == 1) {
                player.displayClientMessage(Component.translatable("bingo.msg.dimension.nether_unlocked"), false);
            } else if (data.boardsCompleted() == 2) {
                player.displayClientMessage(Component.translatable("bingo.msg.dimension.end_unlocked"), false);
            }
            if (data.isGameComplete()) {
                player.displayClientMessage(Component.translatable("bingo.msg.game_complete"), false);
                if (data.config().bingoCount() == BingoWorldConfig.MAX_COUNT) {
                    ItemStack victoryPaper = new ItemStack(Items.PAPER);
                    victoryPaper.set(DataComponents.CUSTOM_NAME, Component.translatable("bingo.reward.victory_paper"));
                    giveReward(player, victoryPaper);
                }
            } else {
                player.displayClientMessage(Component.translatable("bingo.msg.next_board_same_theme"), false);
            }
        }

        data.saveNow(player);
        sync(player);
    }

    private static boolean rewardCard(ServerPlayer player, BingoSavedData data, BingoCard card,
                                      boolean announce) {
        if (card.isCompleted()) {
            return false;
        }

        Registry<Item> items = player.serverLevel().registryAccess().registryOrThrow(Registries.ITEM);
        ResourceLocation id = data.takeSmallReward(player.serverLevel().random, rewardId -> {
            boolean available = items.containsKey(rewardId) && items.get(rewardId) != Items.AIR;
            if (!available) {
                AltBingo.LOGGER.warn("[AltBingo] removing unavailable saved reward item {}", rewardId);
            }
            return available;
        });
        if (id == null) {
            AltBingo.LOGGER.error("[AltBingo] no available small reward for player {}",
                    player.getGameProfile().getName());
            data.saveNow(player);
            player.displayClientMessage(Component.translatable("bingo.error.rewards_exhausted"), false);
            return false;
        }
        ItemStack reward = createRewardStack(player, id);
        if (reward.isEmpty()) {
            return false;
        }
        if (!card.complete()) {
            return false;
        }

        Component rewardName = reward.getHoverName().copy();
        giveReward(player, reward);
        if (announce) {
            Component message = Component.translatable("bingo.msg.card_complete",
                    player.getDisplayName(),
                    Component.translatable(card.type().langKey()),
                    card.displayName(),
                    rewardName);
            player.getServer().getPlayerList().broadcastSystemMessage(message, false);
        }
        return true;
    }

    private static void rewardLine(ServerPlayer player, BingoSavedData data) {
        ResourceLocation id = data.randomLineReward(player.serverLevel().random);
        if (id == null) {
            AltBingo.LOGGER.error("[AltBingo] line reward config is empty for player {}",
                    player.getGameProfile().getName());
            player.displayClientMessage(Component.translatable("bingo.error.line_reward_missing"), false);
            return;
        }
        ItemStack reward = createRewardStack(player, id);
        if (reward.isEmpty()) {
            return;
        }
        Component rewardName = reward.getHoverName().copy();
        giveReward(player, reward);
        player.displayClientMessage(Component.translatable("bingo.msg.line_complete")
                .append(Component.literal(" "))
                .append(rewardName), false);
    }

    private static void giveReward(ServerPlayer player, ItemStack reward) {
        if (!player.addItem(reward)) {
            player.drop(reward, false);
        }
    }

    private static ItemStack createRewardStack(ServerPlayer player, ResourceLocation id) {
        Registry<Item> items = player.serverLevel().registryAccess().registryOrThrow(Registries.ITEM);
        Item item = items.get(id);
        if (item == Items.AIR) {
            AltBingo.LOGGER.error("[AltBingo] reward item is no longer registered: {}", id);
            player.displayClientMessage(Component.translatable("bingo.error.reward_item_missing", id), false);
            return ItemStack.EMPTY;
        }
        return new ItemStack(item);
    }
}
