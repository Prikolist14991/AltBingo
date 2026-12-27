package com.zou.altbingo.worldgen;

import net.minecraft.nbt.CompoundTag;

public final class BingoWorldConfig {
    public static final int MIN_SIZE = 3;
    public static final int MAX_SIZE = 5;
    public static final int MIN_COUNT = 1;
    public static final int MAX_COUNT = 3;
    public static final String DEFAULT_REWARD_FILE = "base";

    private static final String TAG_SIZE = "boardSize";
    private static final String TAG_COUNT = "bingoCount";
    private static final String TAG_REWARD = "rewardFile";

    private int boardSize;
    private int bingoCount;
    private String rewardFile;

    public BingoWorldConfig() {
        this(MIN_SIZE, MIN_COUNT, DEFAULT_REWARD_FILE);
    }

    public BingoWorldConfig(int boardSize, int bingoCount, String rewardFile) {
        this.boardSize = clampSize(boardSize);
        this.bingoCount = clampCount(bingoCount);
        this.rewardFile = rewardFile == null || rewardFile.isBlank()
                ? DEFAULT_REWARD_FILE
                : rewardFile;
    }

    public int boardSize() {
        return this.boardSize;
    }

    public int bingoCount() {
        return this.bingoCount;
    }

    public String rewardFile() {
        return this.rewardFile;
    }

    public void setBoardSize(int boardSize) {
        this.boardSize = clampSize(boardSize);
    }

    public void setBingoCount(int bingoCount) {
        this.bingoCount = clampCount(bingoCount);
    }

    public void setRewardFile(String rewardFile) {
        this.rewardFile = rewardFile == null || rewardFile.isBlank()
                ? DEFAULT_REWARD_FILE
                : rewardFile;
    }

    public static int clampSize(int value) {
        return Math.max(MIN_SIZE, Math.min(MAX_SIZE, value));
    }

    public static int clampCount(int value) {
        return Math.max(MIN_COUNT, Math.min(MAX_COUNT, value));
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putInt(TAG_SIZE, this.boardSize);
        tag.putInt(TAG_COUNT, this.bingoCount);
        tag.putString(TAG_REWARD, this.rewardFile);
        return tag;
    }

    public static BingoWorldConfig fromTag(CompoundTag tag) {
        int size = tag.contains(TAG_SIZE) ? tag.getInt(TAG_SIZE) : MIN_SIZE;
        int count = tag.contains(TAG_COUNT) ? tag.getInt(TAG_COUNT) : MIN_COUNT;
        String reward = tag.contains(TAG_REWARD) ? tag.getString(TAG_REWARD) : DEFAULT_REWARD_FILE;
        return new BingoWorldConfig(size, count, reward);
    }
}
