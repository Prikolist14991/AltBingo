package com.zou.altbingo.data;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.bingo.BingoBoard;
import com.zou.altbingo.bingo.BingoCard;
import com.zou.altbingo.bingo.BingoCardType;
import com.zou.altbingo.bingo.BingoGenerator;
import com.zou.altbingo.bingo.BingoProgression;
import com.zou.altbingo.bingo.theme.BingoTheme;
import com.zou.altbingo.rewards.RewardConfig;
import com.zou.altbingo.rewards.RewardPool;
import com.zou.altbingo.worldgen.BingoWorldConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

public final class BingoSavedData extends SavedData {
    private static final String SINGLEPLAYER_DATA_KEY = "altbingo_singleplayer";
    private static final String TAG_INITIALIZED = "initialized";
    private static final String TAG_CONFIG = "config";
    private static final String TAG_BOARD = "board";
    private static final String TAG_USED_TARGETS = "usedTargets";
    private static final String TAG_THEME = "theme";
    private static final String TAG_PLAYED_THEMES = "playedThemes";
    private static final String TAG_BOARDS_COMPLETED = "boardsCompleted";
    private static final String TAG_GAME_COMPLETE = "gameComplete";
    private static final String TAG_SMALL_REWARDS = "smallRewards";
    private static final String TAG_REMAINING_REWARDS = "remainingRewards";
    private static final String TAG_LINE_REWARDS = "lineRewards";
    private static final Factory<BingoSavedData> FACTORY =
            new Factory<>(BingoSavedData::new, BingoSavedData::load, null);

    private boolean initialized;
    private BingoWorldConfig config = new BingoWorldConfig();
    private BingoBoard board;
    private String themeId = "";
    private final List<String> playedThemes = new ArrayList<>();
    private final Map<BingoCardType, Set<ResourceLocation>> usedTargets = newUsedTargetSets();
    private int boardsCompleted;
    private boolean gameComplete;
    private List<ResourceLocation> smallRewards = new ArrayList<>();
    private List<ResourceLocation> lineRewards = new ArrayList<>();
    private RewardPool rewardPool = new RewardPool(List.of());

    private BingoSavedData() {
    }

    public static BingoSavedData get(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        DimensionDataStorage storage = server.overworld().getDataStorage();
        if (server.isSingleplayerOwner(player.getGameProfile())) {
            BingoSavedData data = storage.get(FACTORY, SINGLEPLAYER_DATA_KEY);
            if (data != null) {
                return data;
            }

            BingoSavedData legacyData = findLatestLegacyData(server, storage);
            if (legacyData != null) {
                BingoSavedData migratedData = BingoSavedData.load(
                        legacyData.save(new CompoundTag(), server.registryAccess()), server.registryAccess());
                storage.set(SINGLEPLAYER_DATA_KEY, migratedData);
                migratedData.setDirty();
                storage.save();
                AltBingo.LOGGER.info("[AltBingo] migrated singleplayer Bingo state to a stable world key");
                return migratedData;
            }

            return storage.computeIfAbsent(FACTORY, SINGLEPLAYER_DATA_KEY);
        }

        UUID playerId = player.getUUID();
        String dataKey = "altbingo_" + playerId;
        return storage.computeIfAbsent(FACTORY, dataKey);
    }

    private static BingoSavedData findLatestLegacyData(MinecraftServer server, DimensionDataStorage storage) {
        Path dataDirectory = server.getWorldPath(LevelResource.ROOT).resolve("data");
        if (Files.notExists(dataDirectory)) {
            return null;
        }

        BingoSavedData latestData = null;
        java.nio.file.attribute.FileTime latestModified = null;

        try (DirectoryStream<Path> files = Files.newDirectoryStream(dataDirectory, "altbingo_*.dat")) {
            for (Path file : files) {
                String fileName = file.getFileName().toString();
                String dataKey = fileName.substring(0, fileName.length() - ".dat".length());
                String legacyPlayerId = dataKey.substring("altbingo_".length());
                try {
                    UUID.fromString(legacyPlayerId);
                } catch (IllegalArgumentException ignored) {
                    continue;
                }

                BingoSavedData candidate = storage.get(FACTORY, dataKey);
                if (candidate == null || !candidate.isInitialized()) {
                    continue;
                }

                java.nio.file.attribute.FileTime modified = Files.getLastModifiedTime(file);
                if (latestModified == null || modified.compareTo(latestModified) > 0) {
                    latestData = candidate;
                    latestModified = modified;
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not inspect legacy Bingo saves in " + dataDirectory, e);
        }

        return latestData;
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public BingoWorldConfig config() {
        return this.config;
    }

    public BingoBoard board() {
        return this.board;
    }

    public String themeId() {
        return this.themeId;
    }

    public List<String> playedThemes() {
        return List.copyOf(this.playedThemes);
    }

    public int boardsCompleted() {
        return this.boardsCompleted;
    }

    public boolean isGameComplete() {
        return this.gameComplete;
    }

    public void saveNow(ServerPlayer player) {
        this.setDirty();
        player.getServer().overworld().getDataStorage().save();
    }

    public boolean isAwaitingTheme() {
        return this.initialized && !this.gameComplete && this.board == null
                && this.boardsCompleted < this.config.bingoCount();
    }

    public boolean hasPlayedTheme(String theme) {
        return this.playedThemes.contains(theme);
    }

    public void initialize(BingoWorldConfig config, RewardConfig rewards) {
        this.config = new BingoWorldConfig(config.boardSize(), config.bingoCount(), config.rewardFile());
        this.smallRewards = new ArrayList<>(rewards.smallRewards());
        this.lineRewards = new ArrayList<>(rewards.lineRewards());
        this.rewardPool = new RewardPool(this.smallRewards);
        this.initialized = true;
        this.setDirty();
    }

    public void startBoard(BingoTheme theme, ServerLevel level) {
        if (!isAwaitingTheme()) {
            throw new IllegalStateException("Player is not waiting to choose a bingo theme");
        }
        BingoBoard newBoard = generateBoard(theme, level);
        this.themeId = theme.id();
        this.playedThemes.add(theme.id());
        this.board = newBoard;
        this.rewardPool = new RewardPool(this.smallRewards);
        this.setDirty();
    }

    public boolean resumeBoardWithFirstTheme(ServerLevel level) {
        if (!isAwaitingTheme() || this.playedThemes.isEmpty()) {
            return false;
        }

        BingoTheme theme = BingoTheme.byId(this.playedThemes.get(0));
        if (theme == null) {
            throw new IllegalStateException("Saved bingo game references unknown theme: "
                    + this.playedThemes.get(0));
        }
        this.themeId = theme.id();
        this.board = generateBoard(theme, level);
        this.rewardPool = new RewardPool(this.smallRewards);
        this.setDirty();
        return true;
    }

    public boolean repairDuplicateCards(ServerLevel level) {
        if (this.board == null) {
            return false;
        }
        BingoTheme theme = BingoTheme.byId(this.themeId);
        if (theme == null) {
            throw new IllegalStateException("Saved bingo board references unknown theme: " + this.themeId);
        }

        Map<BingoCardType, Set<ResourceLocation>> seenTargets = new EnumMap<>(BingoCardType.class);
        Map<BingoCardType, List<Integer>> replacementIndices = new EnumMap<>(BingoCardType.class);
        for (BingoCardType type : BingoCardType.values()) {
            seenTargets.put(type, new HashSet<>());
            replacementIndices.put(type, new ArrayList<>());
        }
        for (int i = 0; i < this.board.cards().size(); i++) {
            BingoCard card = this.board.cards().get(i);
            if (!isValidTarget(level, card.type(), card.target())
                    || !seenTargets.get(card.type()).add(card.target())) {
                replacementIndices.get(card.type()).add(i);
            }
        }

        boolean repaired = false;
        for (BingoCardType type : BingoCardType.values()) {
            List<Integer> indices = replacementIndices.get(type);
            if (indices.isEmpty()) {
                continue;
            }
            Set<ResourceLocation> used = seenTargets.get(type);
            List<ResourceLocation> replacements = theme.pickTargets(type, indices.size(), level.random,
                    target -> isValidTarget(level, type, target), this.usedTargets.get(type));
            for (int i = 0; i < indices.size(); i++) {
                int cardIndex = indices.get(i);
                BingoCard previous = this.board.cards().get(cardIndex);
                this.board.replaceCard(cardIndex, new BingoCard(type, replacements.get(i),
                        previous.isCompleted(), previous.isAutoCompleted()));
                used.add(replacements.get(i));
                this.usedTargets.get(type).add(replacements.get(i));
                repaired = true;
            }
        }
        if (repaired) {
            this.setDirty();
        }
        return repaired;
    }

    public ResourceLocation takeSmallReward(net.minecraft.util.RandomSource random,
                                            Predicate<ResourceLocation> isAvailable) {
        ResourceLocation reward = this.rewardPool.takeRandom(random, isAvailable);
        this.setDirty();
        return reward;
    }

    public ResourceLocation randomLineReward(net.minecraft.util.RandomSource random) {
        if (this.lineRewards.isEmpty()) {
            return null;
        }
        return this.lineRewards.get(random.nextInt(this.lineRewards.size()));
    }

    public void finishBoard(ServerLevel level) {
        if (this.board == null || !this.board.isFullyComplete()) {
            throw new IllegalStateException("Cannot finish an incomplete bingo board");
        }
        this.boardsCompleted++;
        if (this.boardsCompleted >= this.config.bingoCount()) {
            this.gameComplete = true;
        } else {
            BingoTheme theme = BingoTheme.byId(this.themeId);
            if (theme == null) {
                throw new IllegalStateException("Completed bingo board references unknown theme: "
                        + this.themeId);
            }
            this.board = generateBoard(theme, level);
            this.rewardPool = new RewardPool(this.smallRewards);
        }
        this.setDirty();
    }

    public CompoundTag toSyncTag() {
        return writeTag(new CompoundTag());
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        return writeTag(tag);
    }

    private CompoundTag writeTag(CompoundTag tag) {
        tag.putBoolean(TAG_INITIALIZED, this.initialized);
        tag.put(TAG_CONFIG, this.config.toTag());
        if (this.board != null) {
            tag.put(TAG_BOARD, this.board.toTag());
        }
        CompoundTag usedTargetsTag = new CompoundTag();
        for (BingoCardType type : BingoCardType.values()) {
            usedTargetsTag.put(type.getSerializedName(),
                    toResourceList(new ArrayList<>(this.usedTargets.get(type))));
        }
        tag.put(TAG_USED_TARGETS, usedTargetsTag);
        tag.putString(TAG_THEME, this.themeId);
        tag.put(TAG_PLAYED_THEMES, toStringList(this.playedThemes));
        tag.putInt(TAG_BOARDS_COMPLETED, this.boardsCompleted);
        tag.putBoolean(TAG_GAME_COMPLETE, this.gameComplete);
        tag.put(TAG_SMALL_REWARDS, toResourceList(this.smallRewards));
        tag.put(TAG_REMAINING_REWARDS, toResourceList(this.rewardPool.remaining()));
        tag.put(TAG_LINE_REWARDS, toResourceList(this.lineRewards));
        return tag;
    }

    public static BingoSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        BingoSavedData data = new BingoSavedData();
        data.initialized = tag.getBoolean(TAG_INITIALIZED);
        if (tag.contains(TAG_CONFIG, Tag.TAG_COMPOUND)) {
            data.config = BingoWorldConfig.fromTag(tag.getCompound(TAG_CONFIG));
        }
        if (tag.contains(TAG_BOARD, Tag.TAG_COMPOUND)) {
            data.board = BingoBoard.fromTag(tag.getCompound(TAG_BOARD));
        }
        if (tag.contains(TAG_USED_TARGETS, Tag.TAG_COMPOUND)) {
            CompoundTag usedTargetsTag = tag.getCompound(TAG_USED_TARGETS);
            for (BingoCardType type : BingoCardType.values()) {
                data.usedTargets.get(type).addAll(readResourceList(
                        usedTargetsTag.getList(type.getSerializedName(), Tag.TAG_STRING)));
            }
        }
        if (data.board != null) {
            data.recordBoardTargets(data.board);
        }
        data.themeId = tag.getString(TAG_THEME);
        data.playedThemes.addAll(readStringList(tag.getList(TAG_PLAYED_THEMES, Tag.TAG_STRING)));
        data.boardsCompleted = Math.max(0, tag.getInt(TAG_BOARDS_COMPLETED));
        data.gameComplete = tag.getBoolean(TAG_GAME_COMPLETE);
        data.smallRewards = readResourceList(tag.getList(TAG_SMALL_REWARDS, Tag.TAG_STRING));
        data.rewardPool = RewardPool.fromRemaining(
                readResourceList(tag.getList(TAG_REMAINING_REWARDS, Tag.TAG_STRING)));
        data.lineRewards = readResourceList(tag.getList(TAG_LINE_REWARDS, Tag.TAG_STRING));
        return data;
    }

    private boolean isValidTarget(ServerLevel level, BingoCardType type, ResourceLocation target) {
        boolean exists = switch (type) {
            case MOB_KILL -> {
                Registry<EntityType<?>> entityTypes = level.registryAccess().registryOrThrow(Registries.ENTITY_TYPE);
                yield entityTypes.containsKey(target);
            }
            case ITEM -> {
                Registry<Item> items = level.registryAccess().registryOrThrow(Registries.ITEM);
                yield items.containsKey(target) && items.get(target) != Items.AIR;
            }
            case ADVANCEMENT -> level.getServer().getAdvancements().get(target) != null;
        };
        return exists && BingoProgression.isTargetAvailable(type, target, this.config, this.boardsCompleted);
    }

    private BingoBoard generateBoard(BingoTheme theme, ServerLevel level) {
        BingoBoard board = BingoGenerator.generate(theme, this.config.boardSize(), level.random,
                (type, target) -> isValidTarget(level, type, target), this.usedTargets);
        this.recordBoardTargets(board);
        return board;
    }

    private void recordBoardTargets(BingoBoard board) {
        for (BingoCard card : board.cards()) {
            this.usedTargets.get(card.type()).add(card.target());
        }
    }

    private static Map<BingoCardType, Set<ResourceLocation>> newUsedTargetSets() {
        Map<BingoCardType, Set<ResourceLocation>> targets = new EnumMap<>(BingoCardType.class);
        for (BingoCardType type : BingoCardType.values()) {
            targets.put(type, new HashSet<>());
        }
        return targets;
    }

    private static ListTag toStringList(List<String> values) {
        ListTag result = new ListTag();
        values.forEach(value -> result.add(StringTag.valueOf(value)));
        return result;
    }

    private static ListTag toResourceList(List<ResourceLocation> values) {
        ListTag result = new ListTag();
        values.forEach(value -> result.add(StringTag.valueOf(value.toString())));
        return result;
    }

    private static List<String> readStringList(ListTag values) {
        List<String> result = new ArrayList<>(values.size());
        for (int i = 0; i < values.size(); i++) {
            result.add(values.getString(i));
        }
        return result;
    }

    private static List<ResourceLocation> readResourceList(ListTag values) {
        List<ResourceLocation> result = new ArrayList<>(values.size());
        for (int i = 0; i < values.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(values.getString(i));
            if (id != null) {
                result.add(id);
            }
        }
        return result;
    }
}
