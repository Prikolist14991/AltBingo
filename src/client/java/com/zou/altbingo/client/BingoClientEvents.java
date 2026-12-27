package com.zou.altbingo.client;

import com.zou.altbingo.client.screens.BingoBoardScreen;
import com.zou.altbingo.client.screens.BingoThemeScreen;
import com.zou.altbingo.worldgen.BingoWorldConfig;
import com.zou.altbingo.worldgen.BingoWorldConfigHolder;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

public final class BingoClientEvents {
    private BingoClientEvents() {
    }

    public static void register() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> onLogin());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> onLogout());
        ClientTickEvents.END_CLIENT_TICK.register(client -> onClientTick());
    }

    public static void onLogin() {
        ClientBingoState.clear();
        BingoWorldConfig selectedConfig = BingoWorldConfigHolder.pending();
        BingoClientNetworking.sendHello(selectedConfig);
        BingoWorldConfigHolder.setPending(new BingoWorldConfig());
    }

    public static void onLogout() {
        ClientBingoState.clear();
    }

    public static void onClientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        while (BingoKeyBindings.OPEN_BOARD.consumeClick()) {
            if (ClientBingoState.isAwaitingTheme()) {
                if (!(minecraft.screen instanceof BingoThemeScreen)) {
                    minecraft.setScreen(new BingoThemeScreen(null));
                }
            } else if (ClientBingoState.board() != null) {
                minecraft.setScreen(new BingoBoardScreen());
            } else {
                BingoClientNetworking.requestState();
            }
        }
    }

    public static void receiveState(CompoundTag state) {
        ClientBingoState.apply(state);
        Minecraft minecraft = Minecraft.getInstance();
        if (ClientBingoState.isAwaitingTheme() && !(minecraft.screen instanceof BingoThemeScreen)) {
            minecraft.setScreen(new BingoThemeScreen(minecraft.screen));
        }
    }
}
