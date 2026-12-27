package com.zou.altbingo.client.screens;

import com.zou.altbingo.worldgen.BingoWorldConfig;
import com.zou.altbingo.worldgen.BingoWorldConfigHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.network.chat.Component;

import java.util.List;

public class BingoSettingsTab extends GridLayoutTab {
    private static final int CONTROL_WIDTH = 150;

    private final List<String> rewardFiles;
    private int size;
    private int count;
    private String rewardFile;

    public BingoSettingsTab() {
        super(Component.translatable("bingo.world.title"));
        BingoWorldConfig pending = BingoWorldConfigHolder.pending();
        this.size = pending.boardSize();
        this.count = pending.bingoCount();
        this.rewardFile = pending.rewardFile();
        this.rewardFiles = BingoWorldConfigHolder.listRewardFiles();
        if (!this.rewardFiles.contains(this.rewardFile)) {
            this.rewardFile = this.rewardFiles.get(0);
        }

        this.layout.spacing(6);

        this.layout.addChild(sizeTitle(), 0, 0);
        this.layout.addChild(sizeControl(), 1, 0);

        this.layout.addChild(countTitle(), 0, 1);
        this.layout.addChild(countControl(), 1, 1);

        this.layout.addChild(rewardTitle(), 0, 2);
        this.layout.addChild(rewardControl(), 1, 2);
    }

    private StringWidget sizeTitle() {
        return new StringWidget(Component.translatable("bingo.world.size"), Minecraft.getInstance().font).alignRight();
    }

    private StringWidget countTitle() {
        return new StringWidget(Component.translatable("bingo.world.count"), Minecraft.getInstance().font).alignRight();
    }

    private StringWidget rewardTitle() {
        return new StringWidget(Component.translatable("bingo.world.reward"), Minecraft.getInstance().font).alignRight();
    }

    private CycleButton<Integer> sizeControl() {
        return CycleButton.<Integer>builder(value -> Component.translatable("bingo.gui.size", value))
                .withValues(values(BingoWorldConfig.MIN_SIZE, BingoWorldConfig.MAX_SIZE))
                .withInitialValue(this.size)
                .displayOnlyValue()
                .create(0, 0, CONTROL_WIDTH, 20, Component.translatable("bingo.world.size"),
                        (button, value) -> {
                            this.size = value;
                            save();
                        });
    }

    private CycleButton<Integer> countControl() {
        return CycleButton.<Integer>builder(value -> Component.translatable("bingo.gui.count", value))
                .withValues(values(BingoWorldConfig.MIN_COUNT, BingoWorldConfig.MAX_COUNT))
                .withInitialValue(this.count)
                .displayOnlyValue()
                .create(0, 0, CONTROL_WIDTH, 20, Component.translatable("bingo.world.count"),
                        (button, value) -> {
                            this.count = value;
                            save();
                        });
    }

    private CycleButton<String> rewardControl() {
        return CycleButton.<String>builder(value -> Component.translatable("bingo.world.reward").append(Component.literal(": " + value)))
                .withValues(this.rewardFiles)
                .withInitialValue(this.rewardFile)
                .displayOnlyValue()
                .create(0, 0, CONTROL_WIDTH, 20, Component.translatable("bingo.world.reward"),
                        (button, value) -> {
                            this.rewardFile = value;
                            save();
                        });
    }

    private void save() {
        BingoWorldConfigHolder.setPending(new BingoWorldConfig(this.size, this.count, this.rewardFile));
    }


    private static List<Integer> values(int from, int to) {
        List<Integer> result = new java.util.ArrayList<>();
        for (int i = from; i <= to; i++) {
            result.add(i);
        }
        return result;
    }
}
