package com.zou.altbingo.bingo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class BingoBoard {
    private static final String TAG_SIZE = "size";
    private static final String TAG_CARDS = "cards";
    private static final String TAG_REWARDED_LINES = "rewardedLines";

    private final int size;
    private final List<BingoCard> cards;
    private final Set<Integer> rewardedLines = new HashSet<>();

    public BingoBoard(int size, List<BingoCard> cards) {
        if (cards.size() != size * size) {
            throw new IllegalArgumentException("Board needs " + (size * size) + " cards, got " + cards.size());
        }
        this.size = size;
        this.cards = new ArrayList<>(cards);
    }

    public int size() {
        return this.size;
    }

    public int lineCount() {
        return this.size * 2 + 2;
    }

    public List<BingoCard> cards() {
        return this.cards;
    }

    public BingoCard getCard(int row, int col) {
        return this.cards.get(row * this.size + col);
    }

    public void replaceCard(int index, BingoCard card) {
        this.cards.set(index, card);
    }

    public boolean isCardCompleted(int index) {
        return this.cards.get(index).isCompleted();
    }


    public int indexOf(int row, int col) {
        if (row < 0 || col < 0 || row >= this.size || col >= this.size) {
            return -1;
        }
        return row * this.size + col;
    }

    public List<Integer> lineCardIndices(int line) {
        List<Integer> indices = new ArrayList<>();
        if (line < this.size) { // row
            for (int col = 0; col < this.size; col++) {
                indices.add(line * this.size + col);
            }
        } else if (line < this.size * 2) { // column
            int col = line - this.size;
            for (int row = 0; row < this.size; row++) {
                indices.add(row * this.size + col);
            }
        } else if (line == this.size * 2) { // main diagonal
            for (int i = 0; i < this.size; i++) {
                indices.add(i * this.size + i);
            }
        } else if (line == this.size * 2 + 1) { // anti-diagonal
            for (int i = 0; i < this.size; i++) {
                indices.add(i * this.size + (this.size - 1 - i));
            }
        }
        return indices;
    }

    public boolean isLineComplete(int line) {
        for (int index : lineCardIndices(line)) {
            if (!this.cards.get(index).isCompleted()) {
                return false;
            }
        }
        return true;
    }

    public List<Integer> completedUnrewardedLines() {
        List<Integer> result = new ArrayList<>();
        for (int line = 0; line < lineCount(); line++) {
            if (!this.rewardedLines.contains(line) && isLineComplete(line)) {
                result.add(line);
            }
        }
        return result;
    }

    public void markLineRewarded(int line) {
        this.rewardedLines.add(line);
    }

    public boolean isFullyComplete() {
        for (BingoCard card : this.cards) {
            if (!card.isCompleted()) {
                return false;
            }
        }
        return true;
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putInt(TAG_SIZE, this.size);

        ListTag cardList = new ListTag();
        for (BingoCard card : this.cards) {
            cardList.add(card.toTag());
        }
        tag.put(TAG_CARDS, cardList);

        ListTag rewarded = new ListTag();
        for (int line : this.rewardedLines) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("line", line);
            rewarded.add(entry);
        }
        tag.put(TAG_REWARDED_LINES, rewarded);
        return tag;
    }

    public static BingoBoard fromTag(CompoundTag tag) {
        int size = tag.getInt(TAG_SIZE);
        ListTag cardList = tag.getList(TAG_CARDS, Tag.TAG_COMPOUND);
        List<BingoCard> cards = new ArrayList<>(size * size);
        for (int i = 0; i < cardList.size(); i++) {
            cards.add(BingoCard.fromTag(cardList.getCompound(i)));
        }
        BingoBoard board = new BingoBoard(size, cards);
        ListTag rewarded = tag.getList(TAG_REWARDED_LINES, Tag.TAG_COMPOUND);
        for (int i = 0; i < rewarded.size(); i++) {
            board.markLineRewarded(rewarded.getCompound(i).getInt("line"));
        }
        return board;
    }
}
