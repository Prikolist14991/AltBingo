package com.zou.altbingo.network;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.worldgen.BingoWorldConfig;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class BingoPayloads {
    public static final ResourceLocation CLIENT_HELLO = id("client_hello");
    public static final ResourceLocation CHOOSE_THEME = id("choose_theme");
    public static final ResourceLocation REQUEST_STATE = id("request_state");
    public static final ResourceLocation STATE_SYNC = id("state_sync");

    private BingoPayloads() {
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(CLIENT_HELLO,
                (server, player, handler, buffer, responseSender) -> {
                    int boardSize = buffer.readVarInt();
                    int bingoCount = buffer.readVarInt();
                    String rewardFile = buffer.readUtf(64);
                    server.execute(() -> BingoGameService.onClientHello(player,
                            new BingoWorldConfig(boardSize, bingoCount, rewardFile)));
                });
        ServerPlayNetworking.registerGlobalReceiver(CHOOSE_THEME,
                (server, player, handler, buffer, responseSender) -> {
                    String themeId = buffer.readUtf(64);
                    server.execute(() -> BingoGameService.chooseTheme(player, themeId));
                });
        ServerPlayNetworking.registerGlobalReceiver(REQUEST_STATE,
                (server, player, handler, buffer, responseSender) ->
                        server.execute(() -> BingoGameService.sync(player)));
    }

    public static void sendState(ServerPlayer player, CompoundTag state) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        buffer.writeNbt(state.copy());
        ServerPlayNetworking.send(player, STATE_SYNC, buffer);
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation(AltBingo.MOD_ID, path);
    }
}
