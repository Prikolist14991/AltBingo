package com.zou.altbingo.network;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.worldgen.BingoWorldConfig;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Objects;

public final class BingoPayloads {
    private BingoPayloads() {
    }

    public static void registerServerReceivers() {
        PayloadTypeRegistry.playC2S().register(ClientHelloPayload.TYPE, ClientHelloPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ChooseThemePayload.TYPE, ChooseThemePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RequestStatePayload.TYPE, RequestStatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(StateSyncPayload.TYPE, StateSyncPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ClientHelloPayload.TYPE, (payload, context) ->
                BingoGameService.onClientHello(context.player(),
                        new BingoWorldConfig(payload.boardSize(), payload.bingoCount(), payload.rewardFile())));
        ServerPlayNetworking.registerGlobalReceiver(ChooseThemePayload.TYPE, (payload, context) ->
                BingoGameService.chooseTheme(context.player(), payload.themeId()));
        ServerPlayNetworking.registerGlobalReceiver(RequestStatePayload.TYPE, (payload, context) ->
                BingoGameService.sync(context.player()));
    }

    public static void sendState(ServerPlayer player, CompoundTag state) {
        ServerPlayNetworking.send(player, new StateSyncPayload(state.copy()));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, path);
    }

    public record ClientHelloPayload(int boardSize, int bingoCount, String rewardFile)
            implements CustomPacketPayload {
        public static final Type<ClientHelloPayload> TYPE = new Type<>(id("client_hello"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ClientHelloPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> {
                    buffer.writeVarInt(payload.boardSize());
                    buffer.writeVarInt(payload.bingoCount());
                    buffer.writeUtf(payload.rewardFile(), 64);
                },
                buffer -> new ClientHelloPayload(buffer.readVarInt(), buffer.readVarInt(), buffer.readUtf(64)));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record ChooseThemePayload(String themeId) implements CustomPacketPayload {
        public static final Type<ChooseThemePayload> TYPE = new Type<>(id("choose_theme"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ChooseThemePayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeUtf(payload.themeId(), 64),
                buffer -> new ChooseThemePayload(buffer.readUtf(64)));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record RequestStatePayload() implements CustomPacketPayload {
        public static final Type<RequestStatePayload> TYPE = new Type<>(id("request_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, RequestStatePayload> CODEC =
                StreamCodec.unit(new RequestStatePayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record StateSyncPayload(CompoundTag state) implements CustomPacketPayload {
        public static final Type<StateSyncPayload> TYPE = new Type<>(id("state_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, StateSyncPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeNbt(payload.state()),
                buffer -> new StateSyncPayload(Objects.requireNonNull(buffer.readNbt())));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
