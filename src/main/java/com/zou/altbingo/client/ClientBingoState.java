package com.zou.altbingo.client;

import com.zou.altbingo.bingo.BingoBoard;
import com.zou.altbingo.worldgen.BingoWorldConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;


public final class ClientBingoState {
    private static BingoBoard board = null;
    private static BingoWorldConfig config = new BingoWorldConfig();
    private static List<String> playedThemes = List.of();
    private static int boardsCompleted;
    private static boolean initialized;
    private static boolean gameComplete;

    
    private ClientBingoState() {
    }

    public static BingoBoard board() {
        return board;
    }

    public static void setBoard(BingoBoard snapshot) {
        board = snapshot;
    }

    public static BingoWorldConfig config() {
        return config;
    }

    public static List<String> playedThemes() {
        return playedThemes;
    }

    public static int boardsCompleted() {
        return boardsCompleted;
    }

    public static boolean isInitialized() {
        return initialized;
    }

    public static boolean isGameComplete() {
        return gameComplete;
    }

    public static boolean isAwaitingTheme() {
        return initialized && !gameComplete && board == null && boardsCompleted < config.bingoCount();
    }

    public static void apply(CompoundTag tag) {
        initialized = tag.getBoolean("initialized");
        config = tag.contains("config", Tag.TAG_COMPOUND)
                ? BingoWorldConfig.fromTag(tag.getCompound("config"))
                : new BingoWorldConfig();
        board = tag.contains("board", Tag.TAG_COMPOUND)
                ? BingoBoard.fromTag(tag.getCompound("board"))
                : null;
        boardsCompleted = Math.max(0, tag.getInt("boardsCompleted"));
        gameComplete = tag.getBoolean("gameComplete");

        ListTag themes = tag.getList("playedThemes", Tag.TAG_STRING);
        List<String> loadedThemes = new ArrayList<>(themes.size());
        for (int i = 0; i < themes.size(); i++) {
            loadedThemes.add(themes.getString(i));
        }
        playedThemes = List.copyOf(loadedThemes);
    }

    public static void clear() {
        board = null;
        config = new BingoWorldConfig();
        playedThemes = List.of();
        boardsCompleted = 0;
        initialized = false;
        gameComplete = false;
    }
}
