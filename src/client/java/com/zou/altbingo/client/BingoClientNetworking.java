package com.zou.altbingo.client;

import com.zou.altbingo.network.BingoPayloads;
import com.zou.altbingo.worldgen.BingoWorldConfig;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public final class BingoClientNetworking {
    private BingoClientNetworking() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(BingoPayloads.STATE_SYNC,
                (client, handler, buffer, responseSender) -> {
                    var state = buffer.readNbt();
                    if (state != null) {
                        client.execute(() -> BingoClientEvents.receiveState(state));
                    }
                });
    }

    public static void sendHello(BingoWorldConfig config) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        buffer.writeVarInt(config.boardSize());
        buffer.writeVarInt(config.bingoCount());
        buffer.writeUtf(config.rewardFile(), 64);
        ClientPlayNetworking.send(BingoPayloads.CLIENT_HELLO, buffer);
    }

    public static void chooseTheme(String themeId) {
        sendString(BingoPayloads.CHOOSE_THEME, themeId);
    }

    public static void requestState() {
        ClientPlayNetworking.send(BingoPayloads.REQUEST_STATE,
                new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer()));
    }

    private static void sendString(ResourceLocation channel, String value) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        buffer.writeUtf(value, 64);
        ClientPlayNetworking.send(channel, buffer);
    }
}
