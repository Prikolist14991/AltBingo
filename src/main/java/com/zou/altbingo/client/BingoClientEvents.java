package com.zou.altbingo.client;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.client.screens.BingoBoardScreen;
import com.zou.altbingo.client.screens.BingoThemeScreen;
import com.zou.altbingo.network.BingoPayloads;
import com.zou.altbingo.worldgen.BingoWorldConfig;
import com.zou.altbingo.worldgen.BingoWorldConfigHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AltBingo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class BingoClientEvents {
    private BingoClientEvents() {
    }

    @SubscribeEvent
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        ClientBingoState.clear();
        BingoWorldConfig selectedConfig = BingoWorldConfigHolder.pending();
        BingoPayloads.sendHello(selectedConfig);
        BingoWorldConfigHolder.setPending(new BingoWorldConfig());
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientBingoState.clear();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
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
                BingoPayloads.requestState();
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
