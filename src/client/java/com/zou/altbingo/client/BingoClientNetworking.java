package com.zou.altbingo.client;

import com.zou.altbingo.network.BingoPayloads.ChooseThemePayload;
import com.zou.altbingo.network.BingoPayloads.ClientHelloPayload;
import com.zou.altbingo.network.BingoPayloads.RequestStatePayload;
import com.zou.altbingo.network.BingoPayloads.StateSyncPayload;
import com.zou.altbingo.worldgen.BingoWorldConfig;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class BingoClientNetworking {
    private BingoClientNetworking() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(StateSyncPayload.TYPE,
                (payload, context) ->
                        context.client().execute(() -> BingoClientEvents.receiveState(payload.state())));
    }

    public static void sendHello(BingoWorldConfig config) {
        ClientPlayNetworking.send(new ClientHelloPayload(
                config.boardSize(), config.bingoCount(), config.rewardFile()));
    }

    public static void chooseTheme(String themeId) {
        ClientPlayNetworking.send(new ChooseThemePayload(themeId));
    }

    public static void requestState() {
        ClientPlayNetworking.send(new RequestStatePayload());
    }
}
