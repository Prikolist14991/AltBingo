package com.zou.altbingo.client.screens;

import com.zou.altbingo.bingo.BingoBoard;
import com.zou.altbingo.bingo.BingoCard;
import com.zou.altbingo.client.ClientBingoState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class BingoBoardScreen extends Screen {
    private static final int CARD_GAP = 3;
    private static final int MAX_CARD_SIZE = 64;

    public BingoBoardScreen() {
        super(Component.translatable("bingo.gui.title"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderMenuBackground(graphics);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        BingoBoard board = ClientBingoState.board();
        if (board == null) {
            graphics.drawCenteredString(this.font, Component.translatable("bingo.gui.awaiting"),
                    this.width / 2, this.height / 2, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, partialTick);
            return;
        }

        graphics.drawCenteredString(this.font, this.title, this.width / 2, 16, 0xFFFFFF);
        int displayedBoard = ClientBingoState.boardsCompleted() + (ClientBingoState.isGameComplete() ? 0 : 1);
        Component progress = Component.translatable("bingo.gui.progress",
                displayedBoard, ClientBingoState.config().bingoCount());
        graphics.drawCenteredString(this.font, progress, this.width / 2, 30, 0xCFCFCF);
        if (ClientBingoState.isGameComplete()) {
            graphics.drawCenteredString(this.font, Component.translatable("bingo.gui.finished"),
                    this.width / 2, 42, 0x55FF55);
        }

        int size = board.size();
        int maxByWidth = (this.width - 24 - (size - 1) * CARD_GAP) / size;
        int maxByHeight = (this.height - 98 - (size - 1) * CARD_GAP) / size;
        int cellSize = Math.max(20, Math.min(MAX_CARD_SIZE, Math.min(maxByWidth, maxByHeight)));
        int boardWidth = size * cellSize + (size - 1) * CARD_GAP;
        int left = (this.width - boardWidth) / 2;
        int top = Math.max(50, (this.height - boardWidth) / 2);

        for (int index = 0; index < board.cards().size(); index++) {
            BingoCard card = board.cards().get(index);
            int x = left + index % size * (cellSize + CARD_GAP);
            int y = top + index / size * (cellSize + CARD_GAP);
            int color = card.isCompleted() ? 0xFF205030 : 0xFF202020;
            graphics.fill(x, y, x + cellSize, y + cellSize, color);
            graphics.renderOutline(x, y, cellSize, cellSize, card.isCompleted() ? 0xFF55DD77 : 0xFFAAAAAA);
            Component label = card.isCompleted()
                    ? shortLabel(Component.translatable("bingo.card.done"), cellSize - 6)
                    : shortLabel(card.displayName(), cellSize - 6);
            graphics.drawCenteredString(this.font, label, x + cellSize / 2, y + (cellSize - 8) / 2,
                    card.isCompleted() ? 0xFFFFFF : 0xE0E0E0);

            if (mouseX >= x && mouseX < x + cellSize && mouseY >= y && mouseY < y + cellSize) {
                Component tooltip = Component.translatable(card.type().langKey())
                        .append(Component.literal(": "))
                        .append(card.displayName());
                if (card.isAutoCompleted()) {
                    tooltip = tooltip.copy().append(Component.literal(" ("))
                            .append(Component.translatable("bingo.card.auto"))
                            .append(Component.literal(")"));
                }
                graphics.renderTooltip(this.font, tooltip, mouseX, mouseY);
            }
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private Component shortLabel(Component label, int maxWidth) {
        String text = label.getString();
        if (this.font.width(text) > maxWidth) {
            text = this.font.plainSubstrByWidth(text, maxWidth - this.font.width("...")) + "...";
        }
        return Component.literal(text);
    }
}
